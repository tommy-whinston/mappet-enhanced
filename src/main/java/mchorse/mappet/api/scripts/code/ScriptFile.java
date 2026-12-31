package mchorse.mappet.api.scripts.code;

import mchorse.mappet.api.scripts.user.util.IScriptFile;
import org.apache.commons.io.FileUtils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public class ScriptFile implements IScriptFile
{
    private final Path path;

    public ScriptFile(Path path)
    {
        this.path = path;
    }

    @Override
    public Path getPath()
    {
        return this.path;
    }

    @Override
    public String getFullName()
    {
        Path name = this.path.getFileName();

        return name == null ? this.path.toString() : name.toString();
    }

    @Override
    public String getName()
    {
        String name = this.getFullName();
        int dot = name.lastIndexOf('.');

        return dot > 0 ? name.substring(0, dot) : name;
    }

    @Override
    public String getExtension()
    {
        String name = this.getFullName();
        int dot = name.lastIndexOf('.');

        return dot > 0 ? name.substring(dot) : "";
    }

    @Override
    public IScriptFile resolve(String path)
    {
        if (path == null || path.isEmpty())
        {
            return this;
        }

        Path base = this.path.toAbsolutePath().normalize();
        Path target = base.resolve(path).normalize();

        if (!target.startsWith(base))
        {
            throw new IllegalArgumentException("Path escapes the base directory: " + path);
        }

        return new ScriptFile(this.path.resolve(path).normalize());
    }

    @Override
    public boolean isFile()
    {
        return Files.isRegularFile(this.path);
    }

    @Override
    public boolean isDirectory()
    {
        return Files.isDirectory(this.path);
    }

    @Override
    public void write(String content)
    {
        this.ensureParent();

        try
        {
            Files.writeString(this.path, content == null ? "" : content);
        }
        catch (IOException e)
        {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void append(String content)
    {
        this.ensureParent();

        try
        {
            Files.writeString(this.path, content == null ? "" : content, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        }
        catch (IOException e)
        {
            throw new RuntimeException(e);
        }
    }

    @Override
    public String read()
    {
        try
        {
            return Files.readString(this.path);
        }
        catch (IOException e)
        {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void clear()
    {
        this.write("");
    }

    @Override
    public void createFile()
    {
        this.ensureParent();

        try
        {
            if (!Files.exists(this.path))
            {
                Files.createFile(this.path);
            }
        }
        catch (IOException e)
        {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void createDirectory()
    {
        try
        {
            Files.createDirectories(this.path);
        }
        catch (IOException e)
        {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void copy(IScriptFile target)
    {
        if (!(target instanceof ScriptFile scriptFile))
        {
            return;
        }

        try
        {
            if (this.isDirectory())
            {
                FileUtils.copyDirectory(this.path.toFile(), scriptFile.path.toFile());
            }
            else
            {
                scriptFile.ensureParent();
                Files.copy(this.path, scriptFile.path, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            }
        }
        catch (IOException e)
        {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void delete()
    {
        try
        {
            if (this.isDirectory())
            {
                FileUtils.deleteDirectory(this.path.toFile());
            }
            else
            {
                Files.deleteIfExists(this.path);
            }
        }
        catch (IOException e)
        {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void move(IScriptFile target)
    {
        if (!(target instanceof ScriptFile scriptFile))
        {
            return;
        }

        try
        {
            scriptFile.ensureParent();
            Files.move(this.path, scriptFile.path, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        }
        catch (IOException e)
        {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<IScriptFile> list()
    {
        List<IScriptFile> files = new ArrayList<IScriptFile>();

        if (!Files.isDirectory(this.path))
        {
            return files;
        }

        try (Stream<Path> stream = Files.list(this.path))
        {
            stream.forEach((path) -> files.add(new ScriptFile(path)));
        }
        catch (IOException e)
        {
            throw new RuntimeException(e);
        }

        return files;
    }

    private void ensureParent()
    {
        Path parent = this.path.getParent();

        if (parent == null)
        {
            return;
        }

        try
        {
            Files.createDirectories(parent);
        }
        catch (IOException e)
        {
            throw new RuntimeException(e);
        }
    }
}
