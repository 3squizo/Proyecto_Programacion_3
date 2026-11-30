package Implement;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public final class AppNetBeans {
    private AppNetBeans() {
    }

    public static void main(String[] args) {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) {
            // Swing conserva su apariencia predeterminada si Nimbus no está disponible.
        }
        SwingUtilities.invokeLater(() -> {
            ServicioGestorEventos servicio = new ServicioGestorEventos(DatosIniciales.crearGestor());
            VentanaPrincipal ventana = new VentanaPrincipal(servicio);
            ventana.setVisible(true);
        });
    }
}
