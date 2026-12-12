import javax.swing.*;
import java.awt.Component;

public class FinanceUI extends JPanel {
    FinanceUI(Journal journal) {

    }

    void open(Component parent, Art art) {
        Submenu.open(parent, "Finance", art.finance, this);
    }
}
