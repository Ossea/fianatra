package app;

import java.util.ArrayList;

import model.Administrateur;
import model.Contenu;
import model.Cours;
import model.Etudiant;
import model.Evaluable;
import model.FicheRevision;
import model.Matiere;
import model.Question;
import model.Quiz;
import model.Resultat;
import model.Utilisateur;
import service.Chronometre;
import service.ContenuService;
import service.DeroulementQuiz;
import service.MatiereService;
import service.QuestionService;
import service.QuizService;
import service.ResultatService;
import service.UtilisateurService;

/**
 * Jour 12 : test automatique de TOUTES les fonctionnalités, sans interface ni base de données.
 * Chaque vérification affiche OK ou ÉCHEC. Il couvre : les classes du modèle et leurs règles,
 * les services, le quiz (choix, validation, verrouillage, temps écoulé, score), les résultats
 * et la cohérence de toutes les données fournies (matières, leçons, fiches, questions).
 * Il dure environ 4 secondes. Lancez-le avec Run As > Java Application.
 */
public class TestComplet {

    private static int total = 0;
    private static int echecs = 0;

    public static void main(String[] args) throws Exception {
        section("Utilisateurs", () -> testerUtilisateurs());
        section("Matières et contenus", () -> testerMatieresEtContenus());
        section("Question", () -> testerQuestion());
        section("Quiz", () -> testerQuiz());
        section("Chronomètre et déroulement", () -> testerChronometreEtDeroulement());
        section("Services", () -> testerServices());
        section("Résultats", () -> testerResultats());
        section("Données fournies", () -> testerDonneesFournies());

        System.out.println();
        if (echecs == 0) {
            System.out.println("=== TOUS LES TESTS SONT RÉUSSIS (" + total + " vérifications) ===");
        } else {
            System.out.println("=== " + echecs + " ÉCHEC(S) SUR " + total + " VÉRIFICATIONS ===");
        }
        System.exit(echecs == 0 ? 0 : 1);
    }

    // ----------------------------------------------------------------------------------------
    // Utilisateurs
    // ----------------------------------------------------------------------------------------
    private static void testerUtilisateurs() {
        titre("Utilisateurs");
        refuse("un nom vide est refusé", () -> new Etudiant("   ", "3ème"));
        refuse("un nom absent est refusé", () -> new Etudiant(null, "3ème"));
        refuse("un niveau vide est refusé", () -> new Etudiant("Rado", " "));
        refuse("un nom trop long est refusé",
                () -> new Etudiant("A".repeat(Utilisateur.LONGUEUR_MAX_NOM + 1), "3ème"));
        verifier("un nom de la longueur maximale est accepté",
                new Etudiant("A".repeat(Utilisateur.LONGUEUR_MAX_NOM), "3ème").getNom().length()
                        == Utilisateur.LONGUEUR_MAX_NOM);
        verifier("les espaces autour du nom sont retirés", new Etudiant("  Rado ", "3ème").getNom().equals("Rado"));

        // Polymorphisme : un Utilisateur est un Étudiant ou un Administrateur
        Utilisateur eleve = new Etudiant("Rado", "3ème");
        Utilisateur admin = new Administrateur("Chef", "secret");
        verifier("polymorphisme : le rôle dépend de la classe réelle",
                eleve.getRole().equals("Étudiant") && admin.getRole().equals("Administrateur"));
        verifier("le bon mot de passe est reconnu", ((Administrateur) admin).verifierMotDePasse("secret"));
        verifier("un mauvais mot de passe est refusé", !((Administrateur) admin).verifierMotDePasse("faux"));
        refuse("un mot de passe trop court est refusé", () -> new Administrateur("Chef", "abc"));
    }

    // ----------------------------------------------------------------------------------------
    // Matières, cours et fiches
    // ----------------------------------------------------------------------------------------
    private static void testerMatieresEtContenus() {
        titre("Matières, cours et fiches");
        refuse("un nom de matière vide est refusé", () -> new Matiere("", "x"));
        verifier("une description absente devient vide", new Matiere("Maths", null).getDescription().isEmpty());

        Matiere maths = new Matiere("Mathématiques", "Calcul");
        refuse("un cours sans titre est refusé", () -> new Cours(" ", "texte", "3ème", maths));
        refuse("un cours sans texte est refusé", () -> new Cours("Titre", " ", "3ème", maths));
        refuse("un cours sans niveau est refusé", () -> new Cours("Titre", "texte", "", maths));
        refuse("un cours sans matière est refusé", () -> new Cours("Titre", "texte", "3ème", null));
        refuse("une fiche sans mots-clés est refusée",
                () -> new FicheRevision("Titre", "texte", "3ème", maths, " "));

        Contenu cours = new Cours("Thalès", "Le texte du cours.", "3ème", maths);
        Contenu fiche = new FicheRevision("Thalès", "L'essentiel.", "3ème", maths, "parallèles");
        verifier("le type d'un cours est Cours", cours.getType().equals("Cours"));
        verifier("le type d'une fiche est Fiche de révision", fiche.getType().equals("Fiche de révision"));
        verifier("le texte affichable d'un cours contient son titre", cours.texteAffichable().contains("Thalès"));
        verifier("le texte affichable d'une fiche contient ses mots-clés",
                fiche.texteAffichable().contains("parallèles"));
    }

    // ----------------------------------------------------------------------------------------
    // Question
    // ----------------------------------------------------------------------------------------
    private static void testerQuestion() {
        titre("Question");
        Matiere maths = new Matiere("Mathématiques", "Calcul");
        Cours lecon = new Cours("Leçon", "Texte.", "3ème", maths);
        String[] quatre = { "A1", "B2", "C3", "D4" };

        refuse("un énoncé vide est refusé", () -> new Question(" ", quatre, 0, "Expl.", lecon));
        refuse("une seule proposition est refusée", () -> new Question("Q ?", new String[] { "A" }, 0, "E", lecon));
        refuse("sept propositions sont refusées",
                () -> new Question("Q ?", new String[] { "1", "2", "3", "4", "5", "6", "7" }, 0, "E", lecon));
        refuse("une proposition vide est refusée", () -> new Question("Q ?", new String[] { "A", " " }, 0, "E", lecon));
        refuse("une bonne réponse négative est refusée", () -> new Question("Q ?", quatre, -1, "E", lecon));
        refuse("une bonne réponse hors liste est refusée", () -> new Question("Q ?", quatre, 4, "E", lecon));
        refuse("une explication vide est refusée", () -> new Question("Q ?", quatre, 0, "", lecon));
        refuse("une question sans leçon est refusée", () -> new Question("Q ?", quatre, 0, "E", null));

        Question q = new Question("Q ?", quatre, 2, "Expl.", lecon);
        verifier("estCorrecte : la bonne proposition", q.estCorrecte(2));
        verifier("estCorrecte : une mauvaise proposition", !q.estCorrecte(1));
        verifier("la bonne réponse est lisible", q.getBonneReponse().equals("C3"));
        verifier("la matière et le niveau sont ceux de la leçon",
                q.getMatiere() == maths && q.getNiveau().equals("3ème"));
        q.getPropositions().clear();
        verifier("modifier la copie des propositions ne change pas la question", q.getNombrePropositions() == 4);
        quatre[0] = "MODIFIÉ";
        verifier("modifier le tableau d'origine ne change pas la question", q.getPropositions().get(0).equals("A1"));
    }

    // ----------------------------------------------------------------------------------------
    // Quiz : choix, validation, verrouillage, temps écoulé, score
    // ----------------------------------------------------------------------------------------
    private static void testerQuiz() {
        titre("Quiz");
        Matiere maths = new Matiere("Mathématiques", "Calcul");
        Cours lecon = new Cours("Leçon A", "Texte.", "3ème", maths);
        Cours autre = new Cours("Leçon B", "Texte.", "3ème", maths);
        Quiz quiz = new Quiz(lecon);
        for (int i = 1; i <= 3; i++) {
            quiz.ajouterQuestion(new Question("Question " + i + " ?", new String[] { "a", "b", "c" }, 1, "E", lecon));
        }

        refuse("un quiz sans leçon est refusé", () -> new Quiz(null));
        refuse("durée inférieure à 20 s refusée", () -> quiz.setDureeParQuestion(19));
        refuse("durée supérieure à 30 s refusée", () -> quiz.setDureeParQuestion(31));
        quiz.setDureeParQuestion(20);
        quiz.setDureeParQuestion(30);
        verifier("durées 20 et 30 s acceptées", quiz.getDureeParQuestion() == 30);
        refuse("une question d'une autre leçon est refusée", () -> quiz.ajouterQuestion(
                new Question("Autre ?", new String[] { "a", "b" }, 0, "E", autre)));
        refuse("la même question deux fois est refusée", () -> quiz.ajouterQuestion(quiz.getQuestion(0)));
        verifier("le quiz connaît son nombre de questions (Evaluable)", ((Evaluable) quiz).getNombreQuestions() == 3);
        verifier("score de départ : 0", quiz.calculerScore() == 0);

        refuse("valider sans choix est refusé", () -> quiz.valider(0));
        refuse("une proposition inexistante est refusée", () -> quiz.selectionner(0, 3));
        refuse("une question inexistante est refusée", () -> quiz.selectionner(5, 0));

        quiz.selectionner(0, 0);
        quiz.selectionner(0, 1);   // on change d'avis avant de valider
        verifier("un choix non validé ne compte pas dans le score", quiz.calculerScore() == 0);
        quiz.valider(0);
        verifier("après validation, le score compte la bonne réponse", quiz.calculerScore() == 1);
        verifier("la question validée est verrouillée", quiz.estVerrouillee(0));
        refuse("modifier une réponse validée est refusé", () -> quiz.selectionner(0, 2));
        refuse("valider deux fois est refusé", () -> quiz.valider(0));
        refuse("ajouter une question après le début est refusé", () -> quiz.ajouterQuestion(
                new Question("Tard ?", new String[] { "a", "b" }, 0, "E", lecon)));

        quiz.selectionner(1, 2);
        quiz.valider(1);                       // mauvaise réponse
        quiz.selectionner(2, 1);               // choix non validé...
        quiz.expirer(2);                       // ...puis le temps est écoulé
        verifier("temps écoulé : la question est non répondue malgré le choix", quiz.estNonRepondue(2));
        refuse("une question dont le temps est écoulé ne se modifie plus", () -> quiz.selectionner(2, 1));
        verifier("le quiz est terminé quand tout est verrouillé", quiz.estTermine());
        verifier("score final : 1 bonne réponse sur 3", quiz.calculerScore() == 1);
        verifier("une question sans réponse est comptée", quiz.getNombreNonRepondues() == 1);
        verifier("bonne / mauvaise / non répondue sont distinguées",
                quiz.estBonneReponse(0) && !quiz.estBonneReponse(1) && !quiz.estNonRepondue(1));

        quiz.reinitialiserReponses();
        verifier("réinitialiser remet le quiz à zéro",
                quiz.calculerScore() == 0 && !quiz.aCommence() && !quiz.estTermine());
    }

    // ----------------------------------------------------------------------------------------
    // Chronomètre et déroulement
    // ----------------------------------------------------------------------------------------
    private static void testerChronometreEtDeroulement() throws InterruptedException {
        titre("Chronomètre et déroulement (environ 3 secondes)");
        refuse("une durée de 0 seconde est refusée", () -> new Chronometre(0));
        Chronometre chrono = new Chronometre(1);
        verifier("avant le démarrage : pas expiré, temps écoulé nul",
                !chrono.estExpire() && chrono.getTempsEcouleMillis() == 0);
        chrono.demarrer();
        verifier("juste après le démarrage : 1 seconde restante", chrono.getTempsRestantSecondes() == 1 && chrono.estEnCours());
        Thread.sleep(1150);
        verifier("après la durée : expiré, 0 seconde restante", chrono.estExpire() && chrono.getTempsRestantSecondes() == 0);

        Chronometre arrete = new Chronometre(5);
        arrete.demarrer();
        Thread.sleep(200);
        arrete.arreter();
        long figeAvant = arrete.getTempsEcouleMillis();
        Thread.sleep(200);
        verifier("un chronomètre arrêté ne compte plus", arrete.getTempsEcouleMillis() == figeAvant);

        Matiere maths = new Matiere("Mathématiques", "Calcul");
        Cours lecon = new Cours("Leçon", "Texte.", "3ème", maths);
        Quiz quiz = new Quiz(lecon);
        for (int i = 1; i <= 2; i++) {
            quiz.ajouterQuestion(new Question("Q" + i + " ?", new String[] { "a", "b" }, 0, "E", lecon));
        }
        refuse("un quiz sans question ne peut pas se dérouler", () -> new DeroulementQuiz(new Quiz(lecon)));
        refuse("une durée imposée de 0 est refusée", () -> new DeroulementQuiz(quiz, 0));

        DeroulementQuiz d = new DeroulementQuiz(quiz, 1);
        refuse("passer à la suivante sans avoir validé est refusé", () -> d.passerALaSuivante());
        refuse("valider sans choix est refusé", () -> d.valider());
        d.selectionner(0);
        verifier("valider dans le temps réussit", d.valider());
        d.passerALaSuivante();
        d.selectionner(0);
        Thread.sleep(1200);
        verifier("valider après le temps écoulé renvoie faux", !d.valider());
        verifier("la question est alors verrouillée, non répondue", d.estQuestionVerrouillee() && quiz.estNonRepondue(1));
        verifier("le déroulement est terminé après la dernière question", d.estTermine());
        refuse("on ne passe pas après la dernière question", () -> d.passerALaSuivante());
    }

    // ----------------------------------------------------------------------------------------
    // Services
    // ----------------------------------------------------------------------------------------
    private static void testerServices() {
        titre("Services");
        UtilisateurService utilisateurs = new UtilisateurService();
        utilisateurs.ajouterEtudiant("Rado");
        refuse("un profil existant (casse différente) est refusé", () -> utilisateurs.ajouterEtudiant("rado"));
        verifier("un profil se retrouve sans tenir compte de la casse", utilisateurs.trouverParNom(" RADO ") != null);
        verifier("un profil inconnu n'est pas trouvé", utilisateurs.trouverParNom("Inconnu") == null);
        verifier("le niveau par défaut est 3ème", utilisateurs.trouverParNom("Rado").getNiveau().equals("3ème"));

        MatiereService matieres = new MatiereService();
        ContenuService contenus = new ContenuService();
        QuestionService questions = new QuestionService();
        matieres.ajouter(new Matiere("Maths", "x"));
        refuse("une matière en double est refusée", () -> matieres.ajouter(new Matiere("MATHS", "y")));
        Matiere maths = matieres.trouverParNom("Maths");

        Cours coursA = new Cours("Leçon A", "Texte A.", "3ème", maths);
        Cours coursB = new Cours("Leçon B", "Texte B.", "3ème", maths);
        contenus.ajouter(coursA);
        contenus.ajouter(coursB);
        contenus.ajouter(new FicheRevision("Leçon A", "Essentiel.", "3ème", maths, "mot"));
        verifier("un cours et une fiche de même titre sont acceptés", contenus.getContenusParMatiere(maths).size() == 3);
        refuse("un cours en double est refusé",
                () -> contenus.ajouter(new Cours("leçon a", "Autre texte.", "3ème", maths)));
        verifier("trouverCours retrouve un cours", contenus.trouverCours(maths, "leçon b") == coursB);
        verifier("trouverCours ignore les fiches", contenus.getCoursParMatiere(maths).size() == 2);
        verifier("trouverCours renvoie null si le cours n'existe pas", contenus.trouverCours(maths, "Inconnu") == null);

        for (int i = 1; i <= 4; i++) {
            questions.ajouter(new Question("QA" + i + " ?", new String[] { "a", "b", "c" }, i % 3, "E", coursA));
        }
        questions.ajouter(new Question("QB1 ?", new String[] { "a", "b" }, 0, "E", coursB));
        refuse("une question en double dans la leçon est refusée", () -> questions.ajouter(
                new Question("qa1 ?", new String[] { "x", "y" }, 0, "E", coursA)));
        verifier("les questions sont classées par leçon",
                questions.getNombreQuestionsParLecon(coursA) == 4 && questions.getNombreQuestionsParLecon(coursB) == 1);
        verifier("les questions sont aussi comptées par matière", questions.getNombreQuestionsParMatiere(maths) == 5);

        QuizService quizService = new QuizService(questions);
        refuse("un quiz de 0 question est refusé", () -> quizService.creerQuiz(coursA, 0));
        refuse("un quiz sans leçon est refusé", () -> quizService.creerQuiz(null, 3));
        refuse("une leçon sans question est refusée", () -> quizService.creerQuiz(
                new Cours("Vide", "Texte.", "3ème", maths), 3));
        verifier("demander trop de questions donne toutes celles de la leçon",
                quizService.creerQuiz(coursA, 50).getNombreQuestions() == 4);

        // Le tirage ne contient jamais deux fois la même question, et l'ordre varie
        boolean doublon = false;
        boolean ordreDifferent = false;
        Quiz premier = quizService.creerQuiz(coursA, 4);
        for (int essai = 0; essai < 300; essai++) {
            Quiz q = quizService.creerQuiz(coursA, 4);
            for (int a = 0; a < 4; a++) {
                for (int b = a + 1; b < 4; b++) {
                    if (q.getQuestion(a) == q.getQuestion(b)) {
                        doublon = true;
                    }
                }
                if (q.getQuestion(a) != premier.getQuestion(a)) {
                    ordreDifferent = true;
                }
            }
        }
        verifier("300 quiz tirés : aucune question en double", !doublon);
        verifier("l'ordre des questions varie d'un quiz à l'autre", ordreDifferent);
        boolean toutesDeLaLecon = true;
        for (int i = 0; i < premier.getNombreQuestions(); i++) {
            toutesDeLaLecon = toutesDeLaLecon && premier.getQuestion(i).appartientA(coursA);
        }
        verifier("toutes les questions du quiz viennent de sa leçon", toutesDeLaLecon);
    }

    // ----------------------------------------------------------------------------------------
    // Résultats, historique et progression
    // ----------------------------------------------------------------------------------------
    private static void testerResultats() {
        titre("Résultats, historique et progression");
        Etudiant rado = new Etudiant("Rado", "3ème");
        Etudiant lala = new Etudiant("Lala", "3ème");
        Matiere maths = new Matiere("Mathématiques", "x");
        Matiere francais = new Matiere("Français", "x");
        Cours coursMaths = new Cours("Thalès", "Texte.", "3ème", maths);

        refuse("un score supérieur au nombre de questions est refusé", () -> new Resultat(rado, coursMaths, 5, 4, 0));
        refuse("un score négatif est refusé", () -> new Resultat(rado, coursMaths, -1, 4, 0));
        refuse("score + sans réponse > total est refusé", () -> new Resultat(rado, coursMaths, 3, 4, 2));
        refuse("un résultat sans question est refusé", () -> new Resultat(rado, coursMaths, 0, 0, 0));
        refuse("un résultat sans étudiant est refusé", () -> new Resultat(null, coursMaths, 1, 2, 0));

        Resultat r = new Resultat(rado, coursMaths, 3, 4, 0);
        verifier("pourcentage : 3 sur 4 = 75 %", Math.round(r.getPourcentage()) == 75);
        verifier("mauvaises réponses : total - bonnes - sans réponse",
                new Resultat(rado, coursMaths, 2, 5, 1).getNombreMauvaises() == 2);

        ResultatService service = new ResultatService();
        Quiz pasFini = new Quiz(coursMaths);
        pasFini.ajouterQuestion(new Question("Q ?", new String[] { "a", "b" }, 0, "E", coursMaths));
        refuse("le résultat d'un quiz non terminé est refusé", () -> service.creerResultat(rado, pasFini));
        pasFini.selectionner(0, 0);
        pasFini.valider(0);
        Resultat issu = service.creerResultat(rado, pasFini);
        verifier("le résultat d'un quiz terminé : 1 sur 1", issu.getScore() == 1 && issu.getNombreQuestions() == 1);
        verifier("creerResultat n'enregistre pas", service.getNombreResultats() == 0);
        service.enregistrer(issu);
        verifier("sans base de données, la sauvegarde est désactivée", !service.estSauvegardeActive());

        service.enregistrer(new Resultat(rado, coursMaths, 3, 4, 0));
        service.enregistrer(new Resultat(lala, coursMaths, 4, 4, 0));
        verifier("l'historique est séparé par étudiant", service.getResultatsParEtudiant(rado).size() == 2
                && service.getResultatsParEtudiant(lala).size() == 1);

        ArrayList<Matiere> liste = new ArrayList<>();
        liste.add(maths);
        liste.add(francais);
        double[] moyennes = service.calculerMoyennes(rado, liste);
        verifier("progression : moyenne de Rado en maths = (100 + 75) / 2", Math.round(moyennes[0]) == 88);
        verifier("progression : aucun quiz en français", moyennes[1] < 0);
        verifier("le nombre de quiz par matière est compté", service.compterResultats(rado, maths) == 2
                && service.compterResultats(rado, francais) == 0);
    }

    // ----------------------------------------------------------------------------------------
    // Cohérence de toutes les données fournies
    // ----------------------------------------------------------------------------------------
    private static void testerDonneesFournies() {
        titre("Cohérence des données fournies");
        MatiereService matieres = new MatiereService();
        ContenuService contenus = new ContenuService();
        QuestionService questions = new QuestionService();
        new DonneesDeDepart().charger(matieres, contenus);
        new QuestionsDeDepart().charger(questions, matieres, contenus);

        verifier("6 matières", matieres.getNombreMatieres() == 6);
        int totalCours = 0;
        int totalQuestions = 0;
        boolean coursCompletsOk = true;
        boolean fichesOk = true;
        boolean questionsOk = true;
        boolean propositionsDistinctes = true;
        boolean explicationsOk = true;
        boolean textesPropres = true;
        boolean leconsAvecQuiz = true;
        int[] repartition = new int[6];

        for (Matiere matiere : matieres.getMatieres()) {
            ArrayList<Cours> lecons = contenus.getCoursParMatiere(matiere);
            verifier(matiere.getNom() + " : au moins une leçon", !lecons.isEmpty());
            for (Cours lecon : lecons) {
                totalCours++;
                coursCompletsOk = coursCompletsOk && lecon.getContenu().length() > 300;
                textesPropres = textesPropres && estTextePropre(lecon.getContenu());
                boolean uneFiche = false;
                for (Contenu c : contenus.getContenusParMatiere(matiere)) {
                    if (c instanceof FicheRevision && c.getTitre().equalsIgnoreCase(lecon.getTitre())) {
                        uneFiche = true;
                        textesPropres = textesPropres && estTextePropre(c.getContenu());
                    }
                }
                fichesOk = fichesOk && uneFiche;

                ArrayList<Question> quiz = questions.getQuestionsParLecon(lecon);
                leconsAvecQuiz = leconsAvecQuiz && quiz.size() >= 4;
                for (Question q : quiz) {
                    totalQuestions++;
                    questionsOk = questionsOk && q.getNombrePropositions() == 4
                            && q.getIndexBonneReponse() >= 0 && q.getIndexBonneReponse() < 4;
                    repartition[q.getIndexBonneReponse()]++;
                    explicationsOk = explicationsOk && q.getExplication().length() >= 20;
                    textesPropres = textesPropres && estTextePropre(q.getEnonce()) && estTextePropre(q.getExplication());
                    ArrayList<String> p = q.getPropositions();
                    for (int a = 0; a < p.size(); a++) {
                        textesPropres = textesPropres && estTextePropre(p.get(a));
                        for (int b = a + 1; b < p.size(); b++) {
                            if (p.get(a).equalsIgnoreCase(p.get(b))) {
                                propositionsDistinctes = false;
                            }
                        }
                    }
                }
            }
        }
        verifier("11 leçons (cours)", totalCours == 11);
        verifier("44 questions", totalQuestions == 44);
        verifier("chaque cours a un texte substantiel (plus de 300 caractères)", coursCompletsOk);
        verifier("chaque cours a sa fiche de révision", fichesOk);
        verifier("chaque leçon a au moins 4 questions", leconsAvecQuiz);
        verifier("chaque question a 4 propositions et une bonne réponse valide", questionsOk);
        verifier("les propositions d'une même question sont toutes différentes", propositionsDistinctes);
        verifier("chaque question a une explication d'au moins 20 caractères", explicationsOk);
        verifier("aucun texte ne contient de reste de conversion (null, ???, double espace...)", textesPropres);
        boolean repartie = repartition[0] > 0 && repartition[1] > 0 && repartition[2] > 0 && repartition[3] > 0;
        verifier("la bonne réponse n'est pas toujours à la même place (A:" + repartition[0] + " B:" + repartition[1]
                + " C:" + repartition[2] + " D:" + repartition[3] + ")", repartie);
    }

    // Vrai si le texte ne contient aucun reste de conversion : "null", "???", caractère de remplacement,
    // tabulation ou double espace. Les retraits voulus en début de ligne (listes) sont ignorés.
    private static boolean estTextePropre(String texte) {
        String sansRetraits = texte.replaceAll("(?m)^ +", "");
        return !texte.contains("null") && !texte.contains("???") && !texte.contains("\uFFFD")
                && !texte.contains("\t") && !sansRetraits.contains("  ");
    }

    // ----------------------------------------------------------------------------------------
    // Outils de test
    // ----------------------------------------------------------------------------------------
    // Une section de tests : un bloc de code qui peut lever une exception
    private interface Section {
        void lancer() throws Exception;
    }

    // Lance une section ; si une erreur imprévue l'interrompt, elle est comptée comme un échec
    // au lieu d'arrêter tout le programme de test.
    private static void section(String nom, Section section) {
        try {
            section.lancer();
        } catch (Exception e) {
            verifier("la section « " + nom + " » s'est terminée sans erreur imprévue (" + e + ")", false);
        }
    }

    private static void titre(String texte) {
        System.out.println();
        System.out.println("--- " + texte + " ---");
    }

    private static void verifier(String libelle, boolean condition) {
        total++;
        if (condition) {
            System.out.println("OK     : " + libelle);
        } else {
            echecs++;
            System.out.println("ÉCHEC  : " + libelle);
        }
    }

    // Vérifie qu'une action est REFUSÉE par une exception de validation
    private static void refuse(String libelle, Runnable action) {
        try {
            action.run();
            verifier(libelle, false);
        } catch (IllegalArgumentException | IllegalStateException e) {
            verifier(libelle, true);
        }
    }
}
