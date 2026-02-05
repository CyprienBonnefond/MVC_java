

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

public class Puissance4Listener implements PropertyChangeListener {
    private Puissance4 puissance4UI;

    public Puissance4Listener(Puissance4 ui) {
        this.puissance4UI = ui;
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        puissance4UI.mettreAJourGrille();
    }
}