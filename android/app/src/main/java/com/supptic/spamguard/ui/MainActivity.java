package com.supptic.spamguard.ui;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.supptic.spamguard.R;
import com.supptic.spamguard.databinding.ActivityMainBinding;
import com.supptic.spamguard.model.ReponseAnalyse;
import com.supptic.spamguard.viewmodel.AnalyseViewModel;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private AnalyseViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 1. Initialisation de la liaison avec le XML
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setSupportActionBar(binding.toolbar);

        viewModel = new ViewModelProvider(this).get(AnalyseViewModel.class);

        // 2. Gestion du menu (Partie 3)
        binding.toolbar.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();
            if (id == R.id.action_modele) {
                startActivity(new Intent(this, ModeleActivity.class));
                return true;
            }
            return false;
        });

        // 3. Configuration des boutons (Partie 2)
        configurerBoutons();
        observerViewModel();
    }

    private void configurerBoutons() {
        binding.btnColler.setOnClickListener(v -> {
            ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (clipboard != null && clipboard.hasPrimaryClip() && clipboard.getPrimaryClip() != null) {
                ClipData.Item item = clipboard.getPrimaryClip().getItemAt(0);
                if (item != null && item.getText() != null) {
                    binding.etMessage.setText(item.getText().toString());
                } else {
                    Toast.makeText(this, R.string.presse_papiers_vide, Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, R.string.presse_papiers_vide, Toast.LENGTH_SHORT).show();
            }
        });

        binding.chipArnaque.setOnClickListener(v -> binding.etMessage.setText(R.string.texte_exemple_arnaque));
        binding.chipNormal.setOnClickListener(v -> binding.etMessage.setText(R.string.texte_exemple_normal));

        binding.btnAnalyser.setOnClickListener(v -> {
            String texte = binding.etMessage.getText() != null ? binding.etMessage.getText().toString().trim() : "";
            if (texte.isEmpty()) {
                binding.tilMessage.setError(getString(R.string.erreur_vide));
            } else {
                binding.tilMessage.setError(null);
                viewModel.analyser(texte);
            }
        });
    }

    private void observerViewModel() {
        viewModel.getAnalyse().observe(this, resultat -> {
            switch (resultat.etat) {
                case CHARGEMENT:
                    binding.progress.setVisibility(View.VISIBLE);
                    binding.btnAnalyser.setEnabled(false);
                    binding.cardResultat.setVisibility(View.GONE);
                    break;

                case SUCCES:
                    binding.progress.setVisibility(View.GONE);
                    binding.btnAnalyser.setEnabled(true);
                    afficherResultat(resultat.donnees);
                    break;

                case ERREUR:
                    binding.progress.setVisibility(View.GONE);
                    binding.btnAnalyser.setEnabled(true);
                    binding.cardResultat.setVisibility(View.GONE);
                    Toast.makeText(this, resultat.message, Toast.LENGTH_LONG).show();
                    break;
            }
        });
    }

    private void afficherResultat(ReponseAnalyse reponse) {
        binding.cardResultat.setVisibility(View.VISIBLE);

        if (reponse.isSpam()) {
            binding.cardResultat.setStrokeColor(getColor(R.color.danger));
            binding.tvVerdict.setText(R.string.verdict_spam);
            binding.tvVerdict.setTextColor(getColor(R.color.danger));
            binding.tvConseil.setText(R.string.conseil_spam);
        } else {
            binding.cardResultat.setStrokeColor(getColor(R.color.safe));
            binding.tvVerdict.setText(R.string.verdict_fiable);
            binding.tvVerdict.setTextColor(getColor(R.color.safe));
            binding.tvConseil.setText(R.string.conseil_fiable);
        }

        binding.tvConfiance.setText(getString(R.string.confiance_format, reponse.getConfiance()));
    }
}