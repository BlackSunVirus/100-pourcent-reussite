package com.reussite.app.config;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import com.reussite.app.model.Confiance;
import com.reussite.app.model.Etudiant;
import com.reussite.app.model.Question;
import com.reussite.app.model.Reponse;
import com.reussite.app.model.Synthese;
import com.reussite.app.model.Tache;
import com.reussite.app.model.TypeQuestion;
import com.reussite.app.repository.QuestionRepository;
import com.reussite.app.repository.SyntheseRepository;
import com.reussite.app.repository.TacheRepository;
import com.reussite.app.service.EtudiantService;

/**
 * Données d'exemple de la maquette, insérées seulement si aucune synthèse n'existe.
 * Passe après DonneesInitiales (@Order(2)). Désactiver avec journal.donnees-demo=false.
 */
@Component
@Order(2)
@ConditionalOnProperty(name = "journal.donnees-demo", havingValue = "true")
public class DonneesDemo implements CommandLineRunner {

    private final SyntheseRepository syntheses;
    private final TacheRepository taches;
    private final QuestionRepository questions;
    private final EtudiantService etudiantService;
    private final Clock horloge;

    public DonneesDemo(SyntheseRepository syntheses, TacheRepository taches, QuestionRepository questions,
                       EtudiantService etudiantService, Clock horloge) {
        this.syntheses = syntheses;
        this.taches = taches;
        this.questions = questions;
        this.etudiantService = etudiantService;
        this.horloge = horloge;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (syntheses.count() > 0) return;

        // Avant : modifier("Camille", ...) ecrasait le prenom a chaque fois que la base n'avait aucun bilan.
        // Maintenant on garde l'etudiant tel quel (prenom de journal.prenom, puis celui des Reglages).
        Etudiant camille = etudiantService.courant();

        // Comme dans la maquette : on est jeudi, il y a des synthèses lundi, mardi et mercredi
        // (les trois jours qui précèdent aujourd'hui, quel que soit le jour du lancement).
        LocalDate aujourdhui = LocalDate.now(horloge);
        LocalDate lundi = aujourdhui.minusDays(3);
        LocalDate mardi = aujourdhui.minusDays(2);
        LocalDate mercredi = aujourdhui.minusDays(1);

        // 3 soirs de plus avant lundi pour la série "6 soirs d'affilée"
        Synthese dimanche = null;
        for (int i = 3; i >= 1; i--) {
            dimanche = synthese(camille, lundi.minusDays(i), Confiance.MOYEN, "Cours et révisions.");
        }

        Synthese s1 = synthese(camille, lundi, Confiance.MOYEN,
                "Cours de MCD, puis j’ai fait ma fiche de révision MCD.",
                "Ma fiche MCD est finie et claire.", "Les cardinalités 0,n et 1,n.");
        Synthese s2 = synthese(camille, mardi, Confiance.A_L_AISE,
                "Cours de réseaux, préparation de la soutenance.",
                "Le plan de la soutenance est prêt.", "Le modèle OSI.");
        Synthese s3 = synthese(camille, mercredi, Confiance.MAITRISE,
                "TP SQL et Python.", "Mes requêtes avec JOIN fonctionnent.", "Les dictionnaires Python.");

        tache(dimanche, "Faire la fiche MCD", lundi);
        tache(dimanche, "Préparer le plan de la soutenance", mardi);
        tache(s1, "Requêtes SQL avec JOIN", mercredi);
        tache(s2, "Fiche : modèle OSI", null);
        tache(s3, "Exercices sur les dictionnaires Python", null);
    }

    /**
     * Une réponse par question active : les textes vont aux questions TEXTE dans l'ordre, la confiance a l'ECHELLE.
     */
    private Synthese synthese(Etudiant etudiant, LocalDate date, Confiance confiance, String... textes) {
        Synthese s = syntheses.save(new Synthese(etudiant, date, LocalTime.of(21, 15)));
        List<Question> actives = questions.findByActiveTrueOrderByOrdreAscIdAsc();
        int i = 0;
        for (Question q : actives) {
            String contenu = switch (q.getType()) {
                case TEXTE -> i < textes.length ? textes[i++] : null;
                case ECHELLE -> String.valueOf(confiance.getNiveau());
                default -> null;
            };
            s.getReponses().add(new Reponse(s, q, contenu));
        }
        return s;
    }

    private void tache(Synthese synthese, String libelle, LocalDate realiseeLe) {
        Tache t = new Tache(synthese, libelle);
        if (realiseeLe != null) t.realiser(realiseeLe);
        taches.save(t);
    }
}
