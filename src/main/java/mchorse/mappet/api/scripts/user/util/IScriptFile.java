package mchorse.mappet.api.scripts.user.util;

import java.nio.file.Path;
import java.util.List;

/**
 * File system helper exposed to scripts.
 *
 * <p>Paths are resolved relative to the current file and are not allowed to
 * escape the base directory.</p>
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

    /**
     * Resolves a relative path while keeping the result inside this file's
     * directory. Throws an {@link IllegalArgumentException} when the path
     * escapes the base directory.
     */
    IScriptFile resolveSafe(String relativePath);

    /** Returns true if this path is located inside the given root directory. */
    boolean isInside(IScriptFile root);

    /** Returns whether this path exists on the file system. */
    boolean exists();

    /** Returns the file size in bytes, or 0 when the file doesn't exist. */
    long getSize();

    /** Returns the last modification timestamp in milliseconds, or 0 when missing. */
    long getLastModified();

    /** Returns the parent directory, or null when this path has no parent. */
    IScriptFile getParent();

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

    /**
     * Reads the contents of the file, or returns the given default value
     * when the file doesn't exist or cannot be read.
     */
    String readOr(String defaultValue);

    /** Reads all lines of the file as UTF-8. */
    List<String> readLines();

    /** Writes the given lines as UTF-8, separated by line breaks. */
    void writeLines(List<String> lines);

    /** Reads the raw bytes of the file. */
    byte[] readBytes();

    /** Writes the raw bytes to the file, replacing its contents. */
    void writeBytes(byte[] data);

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

    /**
     * Lists the contents of the directory filtered by a glob pattern
     * (for example {@code "*.json"}).
     */
    List<IScriptFile> list(String glob);
}
