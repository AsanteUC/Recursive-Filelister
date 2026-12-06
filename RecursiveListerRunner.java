import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Starts the Recursive File Lister application.
 *
 * @author Asante
 * @version 1.0
 */
public class RecursiveListerRunner
{
    public static void main(String[] args)
    {
        // Use the look and feel of the operating system
        try
        {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        }
        catch (Exception e)
        {
            // keep the default look and feel
        }

        SwingUtilities.invokeLater(() ->
        {
            RecursiveListerFrame frame = new RecursiveListerFrame();
            frame.setVisible(true);
        });
    }
}
