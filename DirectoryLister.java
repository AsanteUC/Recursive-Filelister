import java.io.File;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.function.Consumer;

/**
 * Lists a directory and everything below it using recursion. It has no GUI
 * code: each line of the listing is handed to a Consumer, so the caller decides
 * where the lines go.
 * <p>
 * The recursive method list(File, int) works like this:
 * <ul>
 *   <li>Base case: if the File is an ordinary file, display it.</li>
 *   <li>Recursive case: if it is a directory, display it, then call list on
 *       each of the files and directories inside it.</li>
 * </ul>
 *
 * @author Asante
 * @version 1.0
 */
public class DirectoryLister
{
    private static final String INDENT = "  ";

    private final Consumer<String> output;
    private int fileCount = 0;
    private int directoryCount = 0;

    /**
     * Creates a lister.
     *
     * @param output receives each line of the listing
     */
    public DirectoryLister(Consumer<String> output)
    {
        this.output = output;
    }

    /**
     * Lists a directory and all of its sub directories.
     *
     * @param root the directory to list
     */
    public void list(File root)
    {
        fileCount = 0;
        directoryCount = 0;
        list(root, 0);
    }

    /**
     * The recursive method.
     *
     * @param file  a file or directory to display
     * @param depth how many directories deep it is (used for indenting)
     */
    private void list(File file, int depth)
    {
        String indent = INDENT.repeat(depth);

        if (file.isFile())
        {
            // Terminal condition: a file is simply displayed
            output.accept(indent + file.getName());
            fileCount++;
            return;
        }

        // It is a directory: display it, then recurse on what it holds
        String name = (depth == 0) ? file.getAbsolutePath() : file.getName();
        output.accept(indent + "[DIR] " + name);
        if (depth > 0)
        {
            directoryCount++;
        }

        // Do not follow links to other directories: they can loop back on themselves
        if (depth > 0 && Files.isSymbolicLink(file.toPath()))
        {
            output.accept(indent + INDENT + "(link, not followed)");
            return;
        }

        File[] children = file.listFiles();
        if (children == null)
        {
            output.accept(indent + INDENT + "(cannot read this folder)");
            return;
        }

        Arrays.sort(children, (a, b) -> a.getName().compareToIgnoreCase(b.getName()));
        for (File child : children)
        {
            list(child, depth + 1);
        }
    }

    /**
     * Returns the number of files listed by the last call to list.
     *
     * @return the file count
     */
    public int getFileCount()
    {
        return fileCount;
    }

    /**
     * Returns the number of sub directories listed by the last call to list
     * (the directory that was chosen is not counted).
     *
     * @return the sub directory count
     */
    public int getDirectoryCount()
    {
        return directoryCount;
    }
}
