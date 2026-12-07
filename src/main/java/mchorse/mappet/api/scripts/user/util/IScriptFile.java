package mchorse.mappet.api.scripts.user.util;

import java.nio.file.Path;
import java.util.List;

/**
 * File system helper exposed to scripts.
 */
public interface IScriptFile
{
    /** Returns the underlying Java {@link Path}. */
    Path getPath();

    /** Returns the full name of the file or directory. */
    String getFullName();

    /** Returns the name without the extension. */
    String getName();

    /** Returns the extension including the leading dot, or an empty string. */
    String getExtension();

    /** Resolves a path relative to this file or directory. */
    IScriptFile resolve(String path);

    /** Returns true if this path is a file. */
    boolean isFile();

    /** Returns true if this path is a directory. */
    boolean isDirectory();

    /** Writes content to the file, replacing its contents. */
    void write(String content);

    /** Appends content to the file. */
    void append(String content);

    /** Reads the contents of the file. */
    String read();

    /** Clears the contents of the file. */
    void clear();

    /** Creates an empty file. */
    void createFile();

    /** Creates the directory. */
    void createDirectory();

    /** Copies this file or directory to the target path. */
    void copy(IScriptFile target);

    /** Deletes this file or directory. */
    void delete();

    /** Moves this file or directory to the target path. */
    void move(IScriptFile target);

    /** Lists the contents of the directory. */
    List<IScriptFile> list();
}
