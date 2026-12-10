package mchorse.mappet.docgen;

import com.github.javaparser.JavaParser;
import com.github.javaparser.ParseResult;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.ImportDeclaration;
import com.github.javaparser.ast.Node;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import com.github.javaparser.ast.body.FieldDeclaration;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.body.Parameter;
import com.github.javaparser.ast.body.VariableDeclarator;
import com.github.javaparser.ast.comments.Comment;
import com.github.javaparser.ast.comments.JavadocComment;
import com.github.javaparser.ast.expr.AnnotationExpr;
import com.github.javaparser.ast.type.Type;
import com.github.javaparser.javadoc.Javadoc;
import com.github.javaparser.javadoc.JavadocBlockTag;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.IOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;

/** Generates the in-game scripting documentation directly from Java source and Javadoc. */
public final class ScriptDocsGenerator
{
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

    private ScriptDocsGenerator()
    {}

    public static void main(String[] args) throws IOException
    {
        if (args.length < 2)
        {
            throw new IllegalArgumentException("Usage: ScriptDocsGenerator <output-file> <source-root> [<source-root>...]");
        }

        Path output = Path.of(args[0]);
        List<Path> roots = new ArrayList<>();
        Set<String> excludes = new LinkedHashSet<>();
        Set<String> excludePackages = new LinkedHashSet<>();
        boolean client = false;

        for (int i = 1; i < args.length; i++)
        {
            String arg = args[i];

            if (arg.startsWith("--exclude="))
            {
                excludes.add(arg.substring("--exclude=".length()));
            }
            else if (arg.startsWith("--exclude-package="))
            {
                excludePackages.add(arg.substring("--exclude-package=".length()));
            }
            else if (arg.equals("--client"))
            {
                client = true;
            }
            else
            {
                roots.add(Path.of(arg));
            }
        }

        Documentation docs = generate(roots, client);

        if (!excludes.isEmpty() || !excludePackages.isEmpty())
        {
            docs.classes.removeIf(docClass ->
                excludes.stream().anyMatch(docClass.name::endsWith)
                    || excludePackages.stream().anyMatch(pkg -> docClass.name.equals(pkg) || docClass.name.startsWith(pkg + ".")));
            docs.packages.removeIf(docPackage ->
                excludePackages.stream().anyMatch(pkg -> docPackage.name.equals(pkg) || docPackage.name.startsWith(pkg + ".")));
        }

        Path parent = output.toAbsolutePath().getParent();

        if (parent != null)
        {
            Files.createDirectories(parent);
        }

        Path temporary = Files.createTempFile(parent, "docs-", ".json.tmp");

        try
        {
            try (Writer writer = Files.newBufferedWriter(temporary, StandardCharsets.UTF_8))
            {
                GSON.toJson(docs, writer);
            }

            try
            {
                Files.move(temporary, output, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            }
            catch (java.nio.file.AtomicMoveNotSupportedException ignored)
            {
                Files.move(temporary, output, StandardCopyOption.REPLACE_EXISTING);
            }
        }
        finally
        {
            Files.deleteIfExists(temporary);
        }

        long undocumented = docs.classes.stream()
            .flatMap(docClass -> docClass.methods.stream())
            .filter(method -> method.doc.isBlank())
            .count();

        System.out.println("Generated " + output + " (" + docs.classes.size() + " classes, "
            + docs.classes.stream().mapToInt(value -> value.methods.size()).sum() + " methods, "
            + undocumented + " methods without Javadoc descriptions)");
    }

    public static Documentation generate(List<Path> roots, boolean client) throws IOException
    {
        JavaParser parser = new JavaParser();
        Documentation docs = new Documentation();
        Map<String, DocPackage> packages = new LinkedHashMap<>();
        List<Path> files = new ArrayList<>();

        for (Path root : roots)
        {
            if (!Files.exists(root))
            {
                continue;
            }

            try (Stream<Path> stream = Files.walk(root))
            {
                stream.filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString().endsWith(".java"))
                    .forEach(files::add);
            }
        }

        files.sort(Comparator.comparing(Path::toString));

        for (Path source : files)
        {
            ParseResult<CompilationUnit> result = parser.parse(source);
            CompilationUnit unit = result.getResult().orElse(null);

            if (unit == null)
            {
                System.err.println("Skipping unparseable source: " + source);
                continue;
            }

            String packageName = unit.getPackageDeclaration().map(value -> value.getNameAsString()).orElse("");
            packages.computeIfAbsent(packageName, value -> new DocPackage(value, ""));

            if (source.getFileName().toString().equals("package-info.java"))
            {
                DocPackage docPackage = packages.get(packageName);
                docPackage.doc = selectSide(unit.getPackageDeclaration()
                    .map(Node::getComment)
                    .flatMap(value -> value)
                    .map(ScriptDocsGenerator::commentText)
                    .orElseGet(() -> unit.getComment().map(ScriptDocsGenerator::commentText).orElse("")), client);
                continue;
            }

            TypeResolver resolver = new TypeResolver(unit, packageName);

            for (ClassOrInterfaceDeclaration declaration : unit.findAll(ClassOrInterfaceDeclaration.class))
            {
                if (!declaration.isTopLevelType() || !declaration.isPublic())
                {
                    continue;
                }

                docs.classes.add(compileClass(packageName, declaration, resolver, client));
            }
        }

        docs.classes.sort(Comparator.comparing(value -> value.name));
        docs.packages.addAll(packages.values().stream()
            .filter(value -> !value.name.isBlank())
            .sorted(Comparator.comparing(value -> value.name))
            .toList());

        return docs;
    }

    private static DocClass compileClass(String packageName, ClassOrInterfaceDeclaration declaration, TypeResolver resolver, boolean client)
    {
        DocClass docClass = new DocClass();
        docClass.name = packageName.isBlank() ? declaration.getNameAsString() : packageName + "." + declaration.getNameAsString();
        docClass.doc = selectSide(declaration.getComment().map(ScriptDocsGenerator::commentText).orElse(""), client);
        docClass.superclass = declaration.getExtendedTypes().isEmpty()
            ? null
            : resolver.resolve(declaration.getExtendedTypes().get(0));

        for (Type type : declaration.getImplementedTypes())
        {
            docClass.interfaces.add(resolver.resolve(type));
        }

        /* For interfaces, "extends" represents parent interfaces. */
        if (declaration.isInterface())
        {
            docClass.superclass = null;
            for (Type type : declaration.getExtendedTypes())
            {
                docClass.interfaces.add(resolver.resolve(type));
            }
        }

        for (FieldDeclaration field : declaration.getFields())
        {
            if (!field.isPublic() || field.isStatic())
            {
                continue;
            }

            String doc = selectSide(field.getComment().map(ScriptDocsGenerator::commentText).orElse(""), client);

            for (VariableDeclarator variable : field.getVariables())
            {
                DocField docField = new DocField();

                docField.name = variable.getNameAsString();
                docField.type = resolver.resolve(variable.getType());
                docField.doc = doc;
                docClass.fields.add(docField);
            }
        }

        for (MethodDeclaration method : declaration.getMethods())
        {
            if (!method.isPublic() || method.isStatic())
            {
                continue;
            }

            docClass.methods.add(compileMethod(method, resolver, client));
        }

        return docClass;
    }

    private static DocMethod compileMethod(MethodDeclaration method, TypeResolver resolver, boolean client)
    {
        DocMethod result = new DocMethod();
        Optional<Javadoc> parsedJavadoc = method.getJavadoc();
        result.name = method.getNameAsString();
        result.doc = selectSide(method.getComment().map(ScriptDocsGenerator::commentText).orElse(""), client);
        result.returns = new DocType(resolver.resolve(method.getType()), tagText(parsedJavadoc, JavadocBlockTag.Type.RETURN));

        for (Parameter parameter : method.getParameters())
        {
            result.arguments.add(new DocArgument(
                parameter.getNameAsString(),
                resolver.resolve(parameter.getType()) + (parameter.isVarArgs() ? "..." : ""),
                parameterText(parsedJavadoc, parameter.getNameAsString())
            ));
        }

        for (AnnotationExpr annotation : method.getAnnotations())
        {
            result.annotations.add(resolver.resolveName(annotation.getNameAsString()));
        }

        return result;
    }

    private static String commentText(Comment comment)
    {
        if (comment instanceof JavadocComment javadoc)
        {
            return normalize(javadoc.getContent());
        }

        return normalize(comment.getContent());
    }

    /**
     * Picks the requested side's example block from Javadoc comments marked
     * with {@code <!-- SERVER --> ... <!-- /SERVER -->} or
     * {@code <!-- CLIENT --> ... <!-- /CLIENT -->}. This keeps side-specific
     * examples in a single source file instead of hardcoding replacements in
     * the generator.
     */
    private static String selectSide(String doc, boolean client)
    {
        if (doc == null || doc.isEmpty())
        {
            return "";
        }

        String drop = client ? "SERVER" : "CLIENT";
        String keep = client ? "CLIENT" : "SERVER";

        doc = doc.replaceAll("(?s)<!--\\s*" + drop + "\\s*-->.*?<!--\\s*/" + drop + "\\s*-->\\s*", "");
        doc = doc.replaceAll("(?m)^[ \\t]*<!--\\s*/?" + keep + "\\s*-->[ \\t]*\\r?\\n?", "");

        if (client)
        {
            /* UI component documentation is shared with the server API, but
             * locally opened client UIs are controlled through IScriptClient. */
            doc = doc.replace("IScriptPlayer#openUI", "IScriptClient#openUI")
                .replace("IScriptPlayer#closeUI", "IScriptClient#closeUI")
                .replace("IScriptPlayer#getUIContext", "IScriptClient#getUIContext")
                .replace("c.getSubject().openUI(", "c.getClient().openUI(")
                .replace("c.getSubject().closeUI(", "c.getClient().closeUI(")
                .replace("c.getSubject().getUIContext()", "c.getClient().getUIContext()");
            doc = doc.replaceAll("\\b[A-Za-z_$][\\w$]*\\.openUI\\(", "c.getClient().openUI(")
                .replaceAll("\\b[A-Za-z_$][\\w$]*\\.closeUI\\(", "c.getClient().closeUI(")
                .replaceAll("\\b[A-Za-z_$][\\w$]*\\.getUIContext\\(", "c.getClient().getUIContext(");
        }

        return doc.trim();
    }

    private static String normalize(String content)
    {
        if (content == null || content.isBlank())
        {
            return "";
        }

        String[] lines = content.replace("\r", "").split("\n", -1);
        List<String> normalized = new ArrayList<>();

        for (String line : lines)
        {
            normalized.add(line.replaceFirst("^\\s*\\* ?", ""));
        }

        int first = 0;
        int last = normalized.size() - 1;

        while (first <= last && normalized.get(first).trim().isEmpty()) first++;
        while (last >= first && normalized.get(last).trim().isEmpty()) last--;

        return first > last ? "" : String.join("\n", normalized.subList(first, last + 1)).trim();
    }

    private static String tagText(Optional<Javadoc> javadoc, JavadocBlockTag.Type type)
    {
        return javadoc.flatMap(value -> value.getBlockTags().stream()
                .filter(tag -> tag.getType() == type)
                .findFirst()
                .map(tag -> tag.getContent().toText()))
            .orElse("");
    }

    private static String parameterText(Optional<Javadoc> javadoc, String name)
    {
        return javadoc.flatMap(value -> value.getBlockTags().stream()
                .filter(tag -> tag.getType() == JavadocBlockTag.Type.PARAM)
                .filter(tag -> tag.getName().map(name::equals).orElse(false))
                .findFirst()
                .map(tag -> tag.getContent().toText()))
            .orElse("");
    }

    private static final class TypeResolver
    {
        private static final Set<String> JAVA_LANG = Set.of(
            "Boolean", "Byte", "Character", "Class", "Double", "Enum", "Float", "Integer", "Long",
            "Math", "Number", "Object", "Short", "String", "StringBuilder", "Throwable", "Void", "Override", "Deprecated"
        );

        private final String packageName;
        private final Map<String, String> imports = new LinkedHashMap<>();

        private TypeResolver(CompilationUnit unit, String packageName)
        {
            this.packageName = packageName;

            for (ImportDeclaration declaration : unit.getImports())
            {
                if (!declaration.isAsterisk() && !declaration.isStatic())
                {
                    String qualified = declaration.getNameAsString();
                    imports.put(qualified.substring(qualified.lastIndexOf('.') + 1), qualified);
                }
            }
        }

        private String resolve(Type type)
        {
            String raw = type.asString();
            int generic = raw.indexOf('<');
            String base = generic < 0 ? raw : raw.substring(0, generic);
            String suffix = generic < 0 ? "" : raw.substring(generic);
            int array = base.indexOf('[');
            String arrays = array < 0 ? "" : base.substring(array);
            base = array < 0 ? base : base.substring(0, array);
            return resolveName(base) + arrays + suffix;
        }

        private String resolveName(String name)
        {
            if (name.contains(".") || name.isBlank() || isPrimitive(name)) return name;
            if (imports.containsKey(name)) return imports.get(name);
            if (JAVA_LANG.contains(name)) return "java.lang." + name;
            return packageName.isBlank() ? name : packageName + "." + name;
        }

        private boolean isPrimitive(String name)
        {
            return Set.of("boolean", "byte", "char", "double", "float", "int", "long", "short", "void").contains(name);
        }
    }

    public static final class Documentation
    {
        public final List<DocClass> classes = new ArrayList<>();
        public final List<DocPackage> packages = new ArrayList<>();
    }

    public static final class DocPackage
    {
        public String name;
        public String doc;

        public DocPackage(String name, String doc)
        {
            this.name = name;
            this.doc = doc;
        }
    }

    public static final class DocClass
    {
        public String name;
        public String doc = "";
        public String superclass;
        public final List<String> interfaces = new ArrayList<>();
        public final List<DocMethod> methods = new ArrayList<>();
        public final List<DocField> fields = new ArrayList<>();
    }

    public static final class DocField
    {
        public String name = "";
        public String type = "";
        public String doc = "";
    }

    public static final class DocMethod
    {
        public String name;
        public String doc = "";
        public DocType returns;
        public final List<DocArgument> arguments = new ArrayList<>();
        public final List<String> annotations = new ArrayList<>();
    }

    public static class DocType
    {
        public String type;
        public String doc;

        public DocType(String type, String doc)
        {
            this.type = type;
            this.doc = doc == null ? "" : doc;
        }
    }

    public static final class DocArgument extends DocType
    {
        public String name;

        public DocArgument(String name, String type, String doc)
        {
            super(type, doc);
            this.name = name;
        }
    }
}
