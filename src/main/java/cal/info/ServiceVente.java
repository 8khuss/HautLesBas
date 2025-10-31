package cal.info;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class ServiceVente {

    public ServiceVente(ServiceInventaire serviceInventaire) {
        this.serviceInventaire = serviceInventaire;
    }

    ServiceInventaire serviceInventaire;
    private final List<Vente> ventes = new ArrayList<>();
    private int seq = 1;

    public List<Vente> listerVentes() {
        return new ArrayList<>(ventes);
    }

    // Créer une vente à partir d'une liste d'ids de chaussettes
    public Vente creerVente(List<Integer> ids) {
        if (ids == null || ids.isEmpty()) return null;

        // Good !
        List<Chaussette> prises = new ArrayList<>();
        for (int id : ids) {
            Chaussette c = serviceInventaire.retirerParId(id);
            if (c == null) {
                // rollback

                // Tes noms de variables s'il te plait, il faut qu'ils soient porteur de sens !
                // avec c et r et v et xyz comment veux tu que quelqun ait envie de maintenir ton code
                for (Chaussette r : prises) serviceInventaire.remettre(r);
                return null;
            }
            prises.add(c);
        }

        // Tant qu'à y etre,
        Vente v = new Vente(seq++);
        for (Chaussette c : prises) v.ajouterChaussette(c);
        ventes.add(v);
        return v;
    }

    // Ajouter des chaussettes à une vente existante
    public Vente ajouterAVente(int idVente, List<Integer> ids) {
        Vente v = trouverParId(idVente);
        if (v == null || ids == null || ids.isEmpty()) return null;

        List<Chaussette> prises = new ArrayList<>();
        for (int id : ids) {
            Chaussette c = serviceInventaire.retirerParId(id);
            if (c == null) {
                // rollback local
                for (Chaussette r : prises) serviceInventaire.remettre(r);
                return null;
            }
            prises.add(c);
        }
        for (Chaussette c : prises) v.ajouterChaussette(c);
        return v;
    }

    // Annuler une vente (remet les chaussettes dans l'inventaire)
    public boolean annulerVente(int id) {
        Iterator<Vente> it = ventes.iterator();
        while (it.hasNext()) {
            Vente v = it.next();
            if (v.getIdentifiant() == id) {
                for (Chaussette c : v.getChaussettes()) serviceInventaire.remettre(c);
                it.remove();
                return true;
            }
        }
        return false;
    }

    public Vente trouverParId(int id) {
        for (Vente v : ventes) if (v.getIdentifiant() == id) return v;
        return null;
    }
}
