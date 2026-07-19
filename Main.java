
// View/UI Component Class
import view.LoginView;

// class name is Main
public class Main {
// Program Initialization Method
public static void main(String[] args) {
// GUI Thread Handler
javax.swing.SwingUtilities.invokeLater(new Runnable() {
public void run() {
// UI Creation
new LoginView();
}
});
}
}