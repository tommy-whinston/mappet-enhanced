package mchorse.mappet.api.scripts.user.util;

import java.nio.file.Path;
import java.util.List;

/**
 * File system helper exposed to scripts.
 *
 * <p>Paths are resolved relative to the current file and are not allowed to
 * escape the base directory.</p>
 *
 * <p>Obtain the base directory with {@code mappet.getWorldDir()} and navigate
 * using {@link #resolve(String)} or {@link #resolveSafe(String)}. Directories
 * can be created, listed and traversed, while files can be read, written,
 * appended, copied, moved and deleted.</p>
 *
 * <!-- SERVER -->
 * <pre>{@code
 * function main(c)
 * {
 *     var dir = mappet.getWorldDir().resolve("mappet/notes");
 *     var file = dir.resolve("notes.txt");
 *
 *     dir.createDirectory();
 *     file.write("First line\n");
 *     file.append("Second line\n");
 *
 *     if (file.exists())
 *     {
 *         c.send("File: " + file.getFullName() + " (" + file.readLines().size() + " lines)");
 *         c.send(file.read());
 *     }
 * }
 * }</pre>
 * <!-- /SERVER -->
 * <!-- CLIENT -->
 * <pre>{@code
 * function main(c)
 * {
 *     var dir = mappet.getWorldDir().resolve("mappet/notes");
 *     var file = dir.resolve("notes.txt");
 *
 *     dir.createDirectory();
 *     file.write("First line\n");
 *     file.append("Second line\n");
 *
 *     if (file.exists())
 *     {
 *         c.send("File: " + file.getFullName() + " (" + file.readLines().size() + " lines)");
 *         c.send(file.read());
 *     }
 * }
 * }</pre>
 * <!-- /CLIENT -->
 */
public interface IScriptFile
{
    /**
     * Returns the underlying Java {@link Path}.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var file = mappet.getWorldDir().resolve("mappet/notes.txt");
     *
     *     c.send("Path: " + file.getPath());
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var file = mappet.getWorldDir().resolve("mappet/notes.txt");
     *
     *     c.send("Path: " + file.getPath());
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @return underlying Java path
     */
    Path getPath();

    /**
     * Returns the full name of the file or directory.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var file = mappet.getWorldDir().resolve("mappet/notes.txt");
     *
     *     c.send("File name: " + file.getFullName());
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var file = mappet.getWorldDir().resolve("mappet/notes.txt");
     *
     *     c.send("File name: " + file.getFullName());
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @return full file or directory name
     */
    String getFullName();

    /**
     * Returns the name without the extension.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var file = mappet.getWorldDir().resolve("mappet/notes.txt");
     *
     *     c.send("Name: " + file.getName());
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var file = mappet.getWorldDir().resolve("mappet/notes.txt");
     *
     *     c.send("Name: " + file.getName());
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @return file or directory name without extension
     */
    String getName();

    /**
     * Returns the extension including the leading dot, or an empty string.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var file = mappet.getWorldDir().resolve("mappet/notes.txt");
     *
     *     c.send("Extension: " + file.getExtension());
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var file = mappet.getWorldDir().resolve("mappet/notes.txt");
     *
     *     c.send("Extension: " + file.getExtension());
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @return extension including the leading dot, or an empty string
     */
    String getExtension();

    /**
     * Resolves a path relative to this file or directory.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var dir = mappet.getWorldDir().resolve("mappet");
     *     var file = dir.resolve("notes.txt");
     *
     *     c.send("Resolved: " + file.getFullName());
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var dir = mappet.getWorldDir().resolve("mappet");
     *     var file = dir.resolve("notes.txt");
     *
     *     c.send("Resolved: " + file.getFullName());
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param path relative path to resolve
     * @return resolved script file
     */
    IScriptFile resolve(String path);

    /**
     * Resolves a relative path while keeping the result inside this file's
     * directory. Throws an {@link IllegalArgumentException} when the path
     * escapes the base directory.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var dir = mappet.getWorldDir().resolve("mappet");
     *     var file = dir.resolveSafe("data/notes.txt");
     *
     *     c.send("Safe path: " + file.getFullName());
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var dir = mappet.getWorldDir().resolve("mappet");
     *     var file = dir.resolveSafe("data/notes.txt");
     *
     *     c.send("Safe path: " + file.getFullName());
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param relativePath relative path to resolve
     * @return resolved script file inside the base directory
     */
    IScriptFile resolveSafe(String relativePath);

    /**
     * Returns true if this path is located inside the given root directory.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var root = mappet.getWorldDir();
     *     var file = root.resolve("mappet/notes.txt");
     *
     *     c.send("Inside world dir: " + file.isInside(root));
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var root = mappet.getWorldDir();
     *     var file = root.resolve("mappet/notes.txt");
     *
     *     c.send("Inside world dir: " + file.isInside(root));
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param root root directory to check against
     * @return true if this path is inside the given directory
     */
    boolean isInside(IScriptFile root);

    /**
     * Returns whether this path exists on the file system.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var file = mappet.getWorldDir().resolve("mappet/notes.txt");
     *
     *     c.send("Exists: " + file.exists());
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var file = mappet.getWorldDir().resolve("mappet/notes.txt");
     *
     *     c.send("Exists: " + file.exists());
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @return true if the path exists
     */
    boolean exists();

    /**
     * Returns the file size in bytes, or 0 when the file doesn't exist.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var file = mappet.getWorldDir().resolve("mappet/notes.txt");
     *
     *     c.send("Size in bytes: " + file.getSize());
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var file = mappet.getWorldDir().resolve("mappet/notes.txt");
     *
     *     c.send("Size in bytes: " + file.getSize());
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @return file size in bytes, or 0
     */
    long getSize();

    /**
     * Returns the last modification timestamp in milliseconds, or 0 when missing.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var file = mappet.getWorldDir().resolve("mappet/notes.txt");
     *
     *     c.send("Last modified: " + file.getLastModified());
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var file = mappet.getWorldDir().resolve("mappet/notes.txt");
     *
     *     c.send("Last modified: " + file.getLastModified());
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @return last modification timestamp in milliseconds, or 0
     */
    long getLastModified();

    /**
     * Returns the parent directory, or null when this path has no parent.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var file = mappet.getWorldDir().resolve("mappet/notes.txt");
     *     var parent = file.getParent();
     *
     *     if (parent !== null)
     *     {
     *         c.send("Parent: " + parent.getFullName());
     *     }
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var file = mappet.getWorldDir().resolve("mappet/notes.txt");
     *     var parent = file.getParent();
     *
     *     if (parent !== null)
     *     {
     *         c.send("Parent: " + parent.getFullName());
     *     }
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @return parent directory, or null
     */
    IScriptFile getParent();

    /**
     * Returns true if this path is a file.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var file = mappet.getWorldDir().resolve("mappet/notes.txt");
     *
     *     c.send("Is file: " + file.isFile());
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var file = mappet.getWorldDir().resolve("mappet/notes.txt");
     *
     *     c.send("Is file: " + file.isFile());
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @return true if the path is a file
     */
    boolean isFile();

    /**
     * Returns true if this path is a directory.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var dir = mappet.getWorldDir().resolve("mappet");
     *
     *     c.send("Is directory: " + dir.isDirectory());
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var dir = mappet.getWorldDir().resolve("mappet");
     *
     *     c.send("Is directory: " + dir.isDirectory());
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @return true if the path is a directory
     */
    boolean isDirectory();

    /**
     * Writes content to the file, replacing its contents.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var file = mappet.getWorldDir().resolve("mappet/notes.txt");
     *
     *     file.write("Hello from script!");
     *     c.send("Written " + file.getSize() + " bytes");
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var file = mappet.getWorldDir().resolve("mappet/notes.txt");
     *
     *     file.write("Hello from script!");
     *     c.send("Written " + file.getSize() + " bytes");
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param content text content to write
     */
    void write(String content);

    /**
     * Appends content to the file.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var file = mappet.getWorldDir().resolve("mappet/notes.txt");
     *
     *     file.write("First line");
     *     file.append("\nSecond line");
     *     c.send(file.read());
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var file = mappet.getWorldDir().resolve("mappet/notes.txt");
     *
     *     file.write("First line");
     *     file.append("\nSecond line");
     *     c.send(file.read());
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param content text content to append
     */
    void append(String content);

    /**
     * Reads the contents of the file.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var file = mappet.getWorldDir().resolve("mappet/notes.txt");
     *
     *     if (file.exists())
     *     {
     *         c.send(file.read());
     *     }
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var file = mappet.getWorldDir().resolve("mappet/notes.txt");
     *
     *     if (file.exists())
     *     {
     *         c.send(file.read());
     *     }
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @return file contents as UTF-8 text
     */
    String read();

    /**
     * Reads the contents of the file, or returns the given default value
     * when the file doesn't exist or cannot be read.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var file = mappet.getWorldDir().resolve("mappet/notes.txt");
     *     var content = file.readOr("No notes yet");
     *
     *     c.send(content);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var file = mappet.getWorldDir().resolve("mappet/notes.txt");
     *     var content = file.readOr("No notes yet");
     *
     *     c.send(content);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param defaultValue value returned when the file can't be read
     * @return file contents or the default value
     */
    String readOr(String defaultValue);

    /**
     * Reads all lines of the file as UTF-8.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var file = mappet.getWorldDir().resolve("mappet/lines.txt");
     *     var lines = file.readLines();
     *
     *     for (var i = 0; i < lines.size(); i++)
     *     {
     *         c.send((i + 1) + ": " + lines.get(i));
     *     }
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var file = mappet.getWorldDir().resolve("mappet/lines.txt");
     *     var lines = file.readLines();
     *
     *     for (var i = 0; i < lines.size(); i++)
     *     {
     *         c.send((i + 1) + ": " + lines.get(i));
     *     }
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @return list of file lines
     */
    List<String> readLines();

    /**
     * Writes the given lines as UTF-8, separated by line breaks.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ArrayList = Java.type("java.util.ArrayList");
     *     var lines = new ArrayList();
     *     var file = mappet.getWorldDir().resolve("mappet/lines.txt");
     *
     *     lines.add("First line");
     *     lines.add("Second line");
     *     file.writeLines(lines);
     *     c.send("Wrote " + file.readLines().size() + " lines");
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ArrayList = Java.type("java.util.ArrayList");
     *     var lines = new ArrayList();
     *     var file = mappet.getWorldDir().resolve("mappet/lines.txt");
     *
     *     lines.add("First line");
     *     lines.add("Second line");
     *     file.writeLines(lines);
     *     c.send("Wrote " + file.readLines().size() + " lines");
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param lines lines to write
     */
    void writeLines(List<String> lines);

    /**
     * Reads the raw bytes of the file.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var file = mappet.getWorldDir().resolve("mappet/data.bin");
     *     var bytes = file.readBytes();
     *
     *     c.send("Read " + bytes.length + " byte(s)");
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var file = mappet.getWorldDir().resolve("mappet/data.bin");
     *     var bytes = file.readBytes();
     *
     *     c.send("Read " + bytes.length + " byte(s)");
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @return raw file bytes
     */
    byte[] readBytes();

    /**
     * Writes the raw bytes to the file, replacing its contents.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var file = mappet.getWorldDir().resolve("mappet/data.bin");
     *     var bytes = Java.to([1, 2, 3, 4], "byte[]");
     *
     *     file.writeBytes(bytes);
     *     c.send("File size: " + file.getSize());
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var file = mappet.getWorldDir().resolve("mappet/data.bin");
     *     var bytes = Java.to([1, 2, 3, 4], "byte[]");
     *
     *     file.writeBytes(bytes);
     *     c.send("File size: " + file.getSize());
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param data raw bytes to write
     */
    void writeBytes(byte[] data);

    /**
     * Clears the contents of the file.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var file = mappet.getWorldDir().resolve("mappet/notes.txt");
     *
     *     file.write("Some text");
     *     file.clear();
     *     c.send("Size after clear: " + file.getSize());
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var file = mappet.getWorldDir().resolve("mappet/notes.txt");
     *
     *     file.write("Some text");
     *     file.clear();
     *     c.send("Size after clear: " + file.getSize());
     * }
     * }</pre>
     * <!-- /CLIENT -->
     */
    void clear();

    /**
     * Creates an empty file.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var file = mappet.getWorldDir().resolve("mappet/new_file.txt");
     *
     *     file.createFile();
     *     c.send("Created: " + file.exists());
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var file = mappet.getWorldDir().resolve("mappet/new_file.txt");
     *
     *     file.createFile();
     *     c.send("Created: " + file.exists());
     * }
     * }</pre>
     * <!-- /CLIENT -->
     */
    void createFile();

    /**
     * Creates the directory.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var dir = mappet.getWorldDir().resolve("mappet/saves");
     *
     *     dir.createDirectory();
     *     c.send("Directory exists: " + dir.isDirectory());
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var dir = mappet.getWorldDir().resolve("mappet/saves");
     *
     *     dir.createDirectory();
     *     c.send("Directory exists: " + dir.isDirectory());
     * }
     * }</pre>
     * <!-- /CLIENT -->
     */
    void createDirectory();

    /**
     * Copies this file or directory to the target path.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var dir = mappet.getWorldDir().resolve("mappet");
     *     var source = dir.resolve("notes.txt");
     *     var backup = dir.resolve("notes_backup.txt");
     *
     *     source.write("Backup me");
     *     source.copy(backup);
     *     c.send("Backup contents: " + backup.read());
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var dir = mappet.getWorldDir().resolve("mappet");
     *     var source = dir.resolve("notes.txt");
     *     var backup = dir.resolve("notes_backup.txt");
     *
     *     source.write("Backup me");
     *     source.copy(backup);
     *     c.send("Backup contents: " + backup.read());
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param target destination path
     */
    void copy(IScriptFile target);

    /**
     * Deletes this file or directory.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var file = mappet.getWorldDir().resolve("mappet/notes.txt");
     *
     *     file.write("Temporary");
     *     file.delete();
     *     c.send("Still exists: " + file.exists());
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var file = mappet.getWorldDir().resolve("mappet/notes.txt");
     *
     *     file.write("Temporary");
     *     file.delete();
     *     c.send("Still exists: " + file.exists());
     * }
     * }</pre>
     * <!-- /CLIENT -->
     */
    void delete();

    /**
     * Moves this file or directory to the target path.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var dir = mappet.getWorldDir().resolve("mappet");
     *     var source = dir.resolve("draft.txt");
     *     var target = dir.resolve("final.txt");
     *
     *     source.write("Done");
     *     source.move(target);
     *     c.send("Moved: " + target.exists() + ", old exists: " + source.exists());
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var dir = mappet.getWorldDir().resolve("mappet");
     *     var source = dir.resolve("draft.txt");
     *     var target = dir.resolve("final.txt");
     *
     *     source.write("Done");
     *     source.move(target);
     *     c.send("Moved: " + target.exists() + ", old exists: " + source.exists());
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param target destination path
     */
    void move(IScriptFile target);

    /**
     * Lists the contents of the directory.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var dir = mappet.getWorldDir().resolve("mappet");
     *     var files = dir.list();
     *
     *     for (var i = 0; i < files.size(); i++)
     *     {
     *         c.send(files.get(i).getFullName());
     *     }
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var dir = mappet.getWorldDir().resolve("mappet");
     *     var files = dir.list();
     *
     *     for (var i = 0; i < files.size(); i++)
     *     {
     *         c.send(files.get(i).getFullName());
     *     }
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @return list of files and directories
     */
    List<IScriptFile> list();

    /**
     * Lists the contents of the directory filtered by a glob pattern
     * (for example {@code "*.json"}).
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var dir = mappet.getWorldDir().resolve("mappet");
     *     var files = dir.list("*.json");
     *
     *     c.send("JSON files: " + files.size());
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var dir = mappet.getWorldDir().resolve("mappet");
     *     var files = dir.list("*.json");
     *
     *     c.send("JSON files: " + files.size());
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param glob glob pattern such as {@code "*.json"}
     * @return matching files and directories
     */
    List<IScriptFile> list(String glob);
}
