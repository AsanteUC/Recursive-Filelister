import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DirectoryListerTest
{
    @Test
    void listsFilesAndSubFoldersRecursively(@TempDir File root) throws IOException
    {
        // root/a.txt, root/emptyDir/, root/sub/b.txt, root/sub/deep/c.txt
        Files.createFile(new File(root, "a.txt").toPath());
        Files.createDirectory(new File(root, "emptyDir").toPath());
        File sub = new File(root, "sub");
        Files.createDirectory(sub.toPath());
        Files.createFile(new File(sub, "b.txt").toPath());
        File deep = new File(sub, "deep");
        Files.createDirectory(deep.toPath());
        Files.createFile(new File(deep, "c.txt").toPath());

        List<String> lines = new ArrayList<>();
        DirectoryLister lister = new DirectoryLister(lines::add);
        lister.list(root);

        assertEquals(7, lines.size());
        assertTrue(lines.get(0).startsWith("[DIR] "));
        assertEquals("  a.txt", lines.get(1));
        assertEquals("  [DIR] emptyDir", lines.get(2));
        assertEquals("  [DIR] sub", lines.get(3));
        assertEquals("    b.txt", lines.get(4));
        assertEquals("    [DIR] deep", lines.get(5));
        assertEquals("      c.txt", lines.get(6));

        assertEquals(3, lister.getFileCount());
        assertEquals(3, lister.getDirectoryCount());
    }

    @Test
    void emptyFolderListsOnlyItself(@TempDir File root)
    {
        List<String> lines = new ArrayList<>();
        DirectoryLister lister = new DirectoryLister(lines::add);
        lister.list(root);

        assertEquals(1, lines.size());
        assertEquals(0, lister.getFileCount());
        assertEquals(0, lister.getDirectoryCount());
    }

    @Test
    void countsAreResetForEachListing(@TempDir File root) throws IOException
    {
        Files.createFile(new File(root, "one.txt").toPath());

        List<String> lines = new ArrayList<>();
        DirectoryLister lister = new DirectoryLister(lines::add);
        lister.list(root);
        lister.list(root);

        assertEquals(1, lister.getFileCount());
    }
}
