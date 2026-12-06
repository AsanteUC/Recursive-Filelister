import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.File;
import java.util.List;
import java.util.concurrent.ExecutionException;

/**
 * The Recursive File Lister window. The Start button lets the user pick a
 * directory with a JFileChooser, and the files in it and in all of its sub
 * directories are listed in a scrolling text area.
 * <p>
 * The listing runs in a SwingWorker so the window stays responsive while a
 * large directory is being read.
 *
 * @author Asante
 * @version 1.0
 */
public class RecursiveListerFrame extends JFrame
{
    private JLabel statusLabel;
    private JTextArea listingArea;
    private JButton startButton;

    private final Font titleFont = new Font("SansSerif", Font.BOLD, 30);
    private final Font subtitleFont = new Font("SansSerif", Font.PLAIN, 14);
    private final Font listFont = new Font("Monospaced", Font.PLAIN, 13);
    private final Font buttonFont = new Font("SansSerif", Font.BOLD, 16);

    /**
     * Builds the window.
     */
    public RecursiveListerFrame()
    {
        super("Recursive File Lister");
        setLayout(new BorderLayout());

        add(createTitlePanel(), BorderLayout.NORTH);
        add(createListingPanel(), BorderLayout.CENTER);
        add(createBottomPanel(), BorderLayout.SOUTH);

        setSize(780, 640);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }

    private JPanel createTitlePanel()
    {
        JPanel panel = new JPanel(new GridLayout(2, 1));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 10, 5, 10));

        JLabel title = new JLabel("Recursive File Lister", SwingConstants.CENTER);
        title.setFont(titleFont);
        title.setForeground(new Color(30, 70, 130));

        JLabel subtitle = new JLabel("Choose a folder to list every file in it and in its sub folders",
                SwingConstants.CENTER);
        subtitle.setFont(subtitleFont);

        panel.add(title);
        panel.add(subtitle);
        return panel;
    }

    private JPanel createListingPanel()
    {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 15));

        listingArea = new JTextArea();
        listingArea.setFont(listFont);
        listingArea.setEditable(false);

        JScrollPane scrollPane = new JScrollPane(listingArea);
        scrollPane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Files"));
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createBottomPanel()
    {
        JPanel panel = new JPanel(new BorderLayout());

        statusLabel = new JLabel("Click Start to choose a folder.");
        statusLabel.setFont(subtitleFont);
        statusLabel.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 0));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 25, 10));

        startButton = new JButton("Start");
        startButton.setFont(buttonFont);
        startButton.setPreferredSize(new Dimension(120, 40));
        startButton.addActionListener(ae -> chooseAndList());

        JButton quitButton = new JButton("Quit");
        quitButton.setFont(buttonFont);
        quitButton.setPreferredSize(new Dimension(120, 40));
        quitButton.addActionListener(ae -> quit());

        buttons.add(startButton);
        buttons.add(quitButton);

        panel.add(statusLabel, BorderLayout.NORTH);
        panel.add(buttons, BorderLayout.CENTER);
        return panel;
    }

    /**
     * Shows the folder chooser and starts the listing.
     */
    private void chooseAndList()
    {
        JFileChooser chooser = new JFileChooser(new File(System.getProperty("user.dir")));
        chooser.setDialogTitle("Choose a folder to list");
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        chooser.setAcceptAllFileFilterUsed(false);

        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION)
        {
            return;
        }

        File folder = chooser.getSelectedFile();

        // A whole drive can take hours, so make sure that is what the user wants
        if (folder.getParentFile() == null)
        {
            int choice = JOptionPane.showConfirmDialog(this,
                    "You chose a whole drive. Listing it can take a very long time.\nList it anyway?",
                    "Large Folder", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (choice != JOptionPane.YES_OPTION)
            {
                return;
            }
        }

        listingArea.setText("");
        startButton.setEnabled(false);
        statusLabel.setText("Listing " + folder.getAbsolutePath() + " ...");
        new ListingWorker(folder).execute();
    }

    private void quit()
    {
        int choice = JOptionPane.showConfirmDialog(this, "Are you sure you want to quit?",
                "Quit", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (choice == JOptionPane.YES_OPTION)
        {
            System.exit(0);
        }
    }

    /**
     * Runs the recursive listing on a background thread and sends the lines to
     * the text area as they are found.
     */
    private class ListingWorker extends SwingWorker<DirectoryLister, String>
    {
        private final File folder;

        ListingWorker(File folder)
        {
            this.folder = folder;
        }

        @Override
        protected DirectoryLister doInBackground()
        {
            DirectoryLister lister = new DirectoryLister(line -> publish(line));
            lister.list(folder);
            return lister;
        }

        @Override
        protected void process(List<String> lines)
        {
            StringBuilder sb = new StringBuilder();
            for (String line : lines)
            {
                sb.append(line).append("\n");
            }
            listingArea.append(sb.toString());
            listingArea.setCaretPosition(listingArea.getDocument().getLength());
        }

        @Override
        protected void done()
        {
            startButton.setEnabled(true);
            try
            {
                DirectoryLister lister = get();
                statusLabel.setText("Done: " + lister.getFileCount() + " file(s) in "
                        + lister.getDirectoryCount() + " sub folder(s).");
            }
            catch (InterruptedException | ExecutionException e)
            {
                statusLabel.setText("The listing stopped early.");
                JOptionPane.showMessageDialog(RecursiveListerFrame.this,
                        "The listing could not be completed: " + e.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
