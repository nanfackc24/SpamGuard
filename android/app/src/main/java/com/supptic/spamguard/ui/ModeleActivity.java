package com.supptic.spamguard.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.supptic.spamguard.R;
import com.supptic.spamguard.model.InfosModele;
import com.supptic.spamguard.viewmodel.AnalyseViewModel;

import java.util.Locale;

public class ModeleActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_modele);

        // 1. Configuration de la barre du haut (retour)
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        // 2. Récupération des vues
        View contenu = findViewById(R.id.contenu);
        View progress = findViewById(R.id.progress);
        View layoutErreur = findViewById(R.id.layoutErreur);
        View btnReessayer = findViewById(R.id.btnReessayer);

        // 3. Connexion au ViewModel
        AnalyseViewModel viewModel = new ViewModelProvider(this).get(AnalyseViewModel.class);

        // 4. Observation de l'état (Chargement / Succès / Erreur)
        viewModel.getInfos().observe(this, resultat -> {
            // On affiche la roue de chargement si l'état est CHARGEMENT
            progress.setVisibility(resultat.etat == com.supptic.spamguard.data.Resultat.Etat.CHARGEMENT ? View.VISIBLE : View.GONE);

            switch (resultat.etat) {
                case CHARGEMENT:
                    layoutErreur.setVisibility(View.GONE);
                    break;
                case SUCCES:
                    contenu.setVisibility(View.VISIBLE);
                    afficher(resultat.donnees);
                    break;
                case ERREUR:
                    ((TextView) findViewById(R.id.tvErreur)).setText(resultat.message);
                    layoutErreur.setVisibility(View.VISIBLE);
                    break;
            }
        });

        // 5. Bouton Réessayer en cas d'erreur
        btnReessayer.setOnClickListener(v -> viewModel.chargerInfos());

        // 6. Charger les données au démarrage (si ce n'est pas déjà fait)
        if (viewModel.getInfos().getValue() == null) {
            viewModel.chargerInfos();
        }
    }

    // Méthode pour remplir les textes de l'écran avec les données de l'API
    private void afficher(InfosModele m) {
        ((TextView) findViewById(R.id.tvAlgorithme)).setText(m.getAlgorithme());
        ((TextView) findViewById(R.id.tvDate)).setText(getString(R.string.date_format, m.getDateEntrainement()));

        // Remplissage des 4 tuiles
        remplirTuile(R.id.tuileExactitude, R.string.metrique_exactitude, R.string.aide_exactitude, m.getExactitude());
        remplirTuile(R.id.tuilePrecision, R.string.metrique_precision, R.string.aide_precision, m.getPrecisionSpam());
        remplirTuile(R.id.tuileRappel, R.string.metrique_rappel, R.string.aide_rappel, m.getRappelSpam());
        remplirTuile(R.id.tuileF1, R.string.metrique_f1, R.string.aide_f1, m.getF1Spam());

        // Remplissage des données d'entraînement
        ((TextView) findViewById(R.id.tvNbEntrainement)).setText(getString(R.string.nb_entrainement_format, m.getNbEntrainement()));
        ((TextView) findViewById(R.id.tvNbTest)).setText(getString(R.string.nb_test_format, m.getNbTest()));
    }

    /**
     * Méthode magique qui va chercher les vues à l'intérieur d'une tuile incluse (<include>)
     * et met à jour la valeur (ex: 0.978 -> 97,8%) et la barre de progression.
     */
    private void remplirTuile(int idTuile, int libelle, int aide, double valeur) {
        View tuile = findViewById(idTuile);
        ((TextView) tuile.findViewById(R.id.tvValeur)).setText(String.format(Locale.FRANCE, "%.1f %%", valeur * 100));
        ((TextView) tuile.findViewById(R.id.tvLibelle)).setText(libelle);
        ((TextView) tuile.findViewById(R.id.tvAide)).setText(aide);
        ((LinearProgressIndicator) tuile.findViewById(R.id.barre)).setProgressCompat((int) Math.round(valeur * 100), true);
    }
}