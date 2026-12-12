package app;

import model.Cours;
import model.Matiere;
import model.Question;
import service.ContenuService;
import service.MatiereService;
import service.QuestionService;

/**
 * Charge la banque de questions de départ, tirées des leçons de Fianatra.
 * Chaque leçon a son propre quiz de 4 questions : 4 propositions, une bonne réponse
 * et une explication. Les questions de Malagasy ont été écrites par l'étudiant et sont reprises
 * telles quelles ; seules les explications citent des phrases de la leçon.
 * (Au Jour 10, ces données seront enregistrées dans la base SQLite.)
 */
public class QuestionsDeDepart {

    public void charger(QuestionService questions, MatiereService matieres, ContenuService contenus) {
        // ----- Mathématiques : Statistiques descriptives et probabilités -----
        Cours lecon1 = trouverLecon(matieres, contenus, "Mathématiques",
            "Statistiques descriptives et probabilités");
        ajouter(questions, lecon1,
            "Une urne contient 5 boules rouges et 3 bleues. Quelle est la probabilité de tirer une boule rouge ?",
            new String[] { "5 / 3", "3 / 8", "5 / 8", "1 / 2" }, 2,
            "Cas favorables sur cas possibles : 5 boules rouges sur 8 boules en tout, soit 5 / 8 = 0,625.");
        ajouter(questions, lecon1,
            "Quelle est la médiane de la série ordonnée 4, 6, 7, 9, 10, 12, 15, 18, 20 ?",
            new String[] { "10", "9", "11,2", "12" }, 0,
            "La série compte 9 valeurs : la médiane est la 5ème (quatre valeurs avant, quatre après), c'est 10. Le nombre 11,2 est la moyenne.");
        ajouter(questions, lecon1,
            "Quelle mesure est la plus influencée par une valeur extrême très élevée ?",
            new String[] { "La médiane", "L'écart interquartile", "La moyenne", "Le premier quartile" }, 2,
            "La moyenne tient compte de toutes les valeurs, donc des extrêmes. La médiane les ignore.");
        ajouter(questions, lecon1,
            "Une probabilité peut-elle valoir 1,5 ?",
            new String[] { "Oui, si l'événement est très probable", "Non : elle est toujours comprise entre 0 et 1", "Oui, si on répète plusieurs fois l'expérience", "Seulement pour un événement certain" }, 1,
            "Une probabilité est une proportion : elle reste comprise entre 0 (impossible) et 1 (certain).");

        // ----- Mathématiques : Le théorème de Thalès et sa réciproque -----
        Cours lecon2 = trouverLecon(matieres, contenus, "Mathématiques",
            "Le théorème de Thalès et sa réciproque");
        ajouter(questions, lecon2,
            "Que faut-il pour pouvoir appliquer le théorème de Thalès ?",
            new String[] { "Un angle droit dans le triangle", "Trois points alignés seulement", "Deux triangles de même aire", "Deux droites sécantes coupées par deux droites parallèles" }, 3,
            "Le théorème exige deux conditions : des droites sécantes ET deux parallèles. Sans parallèles, il ne s'applique pas.");
        ajouter(questions, lecon2,
            "Une figure est réduite avec le coefficient 0,6. Par quel nombre son aire est-elle multipliée ?",
            new String[] { "0,6", "0,36", "1,2", "0,216" }, 1,
            "Les longueurs sont multipliées par k, mais les aires par k² : 0,6² = 0,36.");
        ajouter(questions, lecon2,
            "On sait que (MN) // (BC), avec AM = 6 cm, AB = 8 cm et AC = 12 cm. Combien vaut AN ?",
            new String[] { "6 cm", "8 cm", "9 cm", "16 cm" }, 2,
            "AN / AC = AM / AB, donc AN = 12 × 6 / 8 = 9 cm.");
        ajouter(questions, lecon2,
            "Dans la réciproque de Thalès, quelle condition faut-il vérifier en plus de l'égalité des rapports ?",
            new String[] { "Les points sont alignés dans le même ordre", "Le triangle est rectangle", "Les angles sont égaux", "Les côtés ont la même longueur" }, 0,
            "La réciproque demande deux choses : l'égalité des rapports ET l'alignement des points dans le même ordre.");

        // ----- Français : Le lexique -----
        Cours lecon3 = trouverLecon(matieres, contenus, "Français",
            "Le lexique");
        ajouter(questions, lecon3,
            "Lequel de ces mots est un homonyme de « sang » ?",
            new String[] { "cent", "sage", "sanglot", "songe" }, 0,
            "Sang, sans, cent, s'en et sent se prononcent de la même façon mais ont un sens et une orthographe différents.");
        ajouter(questions, lecon3,
            "Quel est l'antonyme (le contraire) de « joli » ?",
            new String[] { "beau", "grand", "vaste", "laid" }, 3,
            "Un antonyme est un mot de sens contraire : joli ≠ laid.");
        ajouter(questions, lecon3,
            "Comment appelle-t-on un mot formé à l'aide d'un préfixe ou d'un suffixe ?",
            new String[] { "un mot composé", "un homonyme", "un mot dérivé", "un antonyme" }, 2,
            "Un mot dérivé est formé d'un radical auquel on ajoute un préfixe ou un suffixe (terre : terrain, enterrer).");
        ajouter(questions, lecon3,
            "Lequel de ces mots est un mot composé ?",
            new String[] { "terrain", "chaton", "enterrement", "grand-mère" }, 3,
            "Un mot composé est formé de plusieurs mots qui existent déjà, ici « grand » et « mère ».");

        // ----- Français : La conjugaison : modes et valeurs de temps -----
        Cours lecon4 = trouverLecon(matieres, contenus, "Français",
            "La conjugaison : modes et valeurs de temps");
        ajouter(questions, lecon4,
            "Dans la phrase « Je désire qu'il soit là », quel est le mode du verbe « soit » ?",
            new String[] { "indicatif", "subjonctif", "impératif", "conditionnel" }, 1,
            "Le subjonctif exprime l'idée d'incertitude et de possibilité, ou un souhait.");
        ajouter(questions, lecon4,
            "Dans « Le ciel était bleu », quelle est la valeur de l'imparfait ?",
            new String[] { "une action brève et soudaine", "un ordre", "une description", "un fait d'avenir" }, 2,
            "L'imparfait exprime une description, une habitude ou une action secondaire à l'arrière-plan du récit.");
        ajouter(questions, lecon4,
            "Quel temps exprime une succession d'actions dans le passé (temps de récit) ?",
            new String[] { "le passé composé", "le futur simple", "le passé simple", "l'imparfait" }, 2,
            "Le passé simple exprime un fait complètement fini, une succession d'actions ou un fait bref et soudain.");
        ajouter(questions, lecon4,
            "Dans la phrase « Marchez lentement ! », quel est le mode du verbe « marchez » ?",
            new String[] { "le subjonctif", "l'impératif", "le conditionnel", "l'indicatif" }, 1,
            "L'impératif exprime essentiellement un ordre, un conseil et une défense, comme dans « Marchez lentement ! » ou « Ne me touche pas ».");

        // ----- Histoire-Géographie : La Guerre froide -----
        Cours lecon5 = trouverLecon(matieres, contenus, "Histoire-Géographie",
            "La Guerre froide");
        ajouter(questions, lecon5,
            "Que désigne l'expression « Guerre froide » ?",
            new String[] { "Une guerre menée en hiver", "L'affrontement entre les USA et l'URSS, sans guerre déclarée entre eux", "Une guerre entre l'Allemagne et la France", "La guerre de Corée uniquement" }, 1,
            "La Guerre froide (1947-1991) est l'affrontement entre deux modèles, sans guerre déclarée entre les deux Grands.");
        ajouter(questions, lecon5,
            "Quelle alliance militaire occidentale naît en 1949 ?",
            new String[] { "Le pacte de Varsovie", "Le Comecon", "Le Kominform", "L'OTAN" }, 3,
            "L'OTAN naît en 1949. Le pacte de Varsovie, son équivalent du bloc soviétique, date de 1955.");
        ajouter(questions, lecon5,
            "En quelle année le mur de Berlin s'ouvre-t-il ?",
            new String[] { "1948", "1961", "1989", "1991" }, 2,
            "1948 : blocus de Berlin. 1961 : construction du mur. 1989 : son ouverture. 1991 : disparition de l'URSS.");
        ajouter(questions, lecon5,
            "Que désigne l'« équilibre de la terreur » ?",
            new String[] { "Chaque camp peut détruire l'autre, donc aucun n'attaque", "Une guerre qui oppose directement les deux Grands", "Le blocus de Berlin en 1948", "La construction du mur de Berlin" }, 0,
            "Avec la course aux armements, chacun peut détruire l'autre : l'attaque directe devient irrationnelle.");

        // ----- Histoire-Géographie : Les deux guerres mondiales -----
        Cours lecon6 = trouverLecon(matieres, contenus, "Histoire-Géographie",
            "Les deux guerres mondiales");
        ajouter(questions, lecon6,
            "Quelle différence y a-t-il entre l'armistice de 1918 et le traité de Versailles de 1919 ?",
            new String[] { "L'armistice suspend les combats ; le traité règle les conditions de la paix", "Il n'y en a aucune, c'est le même événement", "Le traité précède l'armistice", "L'armistice est signé en 1939" }, 0,
            "Un armistice suspend les combats ; un traité de paix en règle les conditions et met fin juridiquement à la guerre. Sept mois les séparent.");
        ajouter(questions, lecon6,
            "Quelle bataille de 1916 est le symbole de la guerre d'usure ?",
            new String[] { "La Marne", "Verdun", "Waterloo", "Stalingrad" }, 1,
            "Verdun dure dix mois : des pertes immenses pour un front qui ne bouge presque pas.");
        ajouter(questions, lecon6,
            "Quelles sont les quatre mobilisations d'une guerre totale ?",
            new String[] { "Militaire, religieuse, sportive et agricole", "Économique, médicale, maritime et aérienne", "Militaire, économique, humaine et idéologique", "Humaine, culturelle, artistique et scolaire" }, 2,
            "Une guerre totale est à la fois militaire, économique, humaine et idéologique.");
        ajouter(questions, lecon6,
            "Quelle est la date du D-Day, le débarquement allié en Normandie ?",
            new String[] { "8 mai 1945", "25 août 1944", "11 novembre 1918", "6 juin 1944" }, 3,
            "D-Day : 6 juin 1944. Paris est libéré le 25 août 1944, et l'Allemagne capitule le 8 mai 1945.");

        // ----- Physique-Chimie : Introduction à la chimie organique -----
        Cours lecon7 = trouverLecon(matieres, contenus, "Physique-Chimie",
            "Introduction à la chimie organique");
        ajouter(questions, lecon7,
            "Combien de liaisons un atome de carbone établit-il toujours dans une molécule ?",
            new String[] { "2", "4", "6", "1" }, 1,
            "Un carbone établit 4 liaisons, un oxygène 2 et un hydrogène 1.");
        ajouter(questions, lecon7,
            "Quelle est la formule brute du propane ?",
            new String[] { "CH4", "C2H6", "C3H8", "C4H10" }, 2,
            "Le préfixe prop- signifie 3 carbones. La formule des alcanes est CnH2n+2 : 2 × 3 + 2 = 8 hydrogènes, soit C3H8.");
        ajouter(questions, lecon7,
            "Quel produit fait se troubler l'eau de chaux ?",
            new String[] { "Le dioxyde de carbone", "L'eau", "Le dioxygène", "Le monoxyde de carbone" }, 0,
            "L'eau de chaux se trouble en présence de dioxyde de carbone. Le sulfate de cuivre anhydre, lui, bleuit en présence d'eau.");
        ajouter(questions, lecon7,
            "On brûle 16 g de méthane avec 64 g de dioxygène, et il se forme 44 g de dioxyde de carbone. Quelle masse d'eau se forme ?",
            new String[] { "20 g", "80 g", "124 g", "36 g" }, 3,
            "La masse se conserve : 16 + 64 = 80 g de réactifs, donc 80 − 44 = 36 g d'eau.");

        // ----- Anglais : Vocabulaire : la ville, les transports et l'environnement -----
        Cours lecon8 = trouverLecon(matieres, contenus, "Anglais",
            "Vocabulaire : la ville, les transports et l'environnement");
        ajouter(questions, lecon8,
            "Que faut-il savoir sur l'expression « public transport » ?",
            new String[] { "On écrit toujours « public transports »", "On dit « a public transport »", "Elle est indénombrable : jamais de -s", "Elle prend un pluriel avec « two »" }, 2,
            "Public transport est indénombrable en anglais britannique. En revanche, traffic jam se compte : two traffic jams.");
        ajouter(questions, lecon8,
            "Quel mot anglais désigne le trajet domicile-travail quotidien ?",
            new String[] { "commute", "outskirts", "landfill", "smog" }, 0,
            "Un commute est le trajet domicile-travail ; celui qui le fait est un commuter. Les outskirts sont la périphérie.");
        ajouter(questions, lecon8,
            "Que signifie « carbon footprint » ?",
            new String[] { "La taille d'une ville", "L'empreinte carbone", "Une piste cyclable", "Un embouteillage" }, 1,
            "Le carbon footprint est la quantité de gaz à effet de serre qu'une activité, une personne ou une ville émet.");
        ajouter(questions, lecon8,
            "Qu'évoque le plus souvent une « suburb » en anglais ?",
            new String[] { "Un quartier d'affaires", "Une zone industrielle", "Une banlieue populaire", "Des maisons avec jardin, habitées par des familles aisées" }, 3,
            "Une suburb anglophone est le plus souvent résidentielle et aisée : c'est l'inverse de la connotation française de « banlieue ».");

        // ----- Anglais : La voix passive (passive voice) -----
        Cours lecon9 = trouverLecon(matieres, contenus, "Anglais",
            "La voix passive (passive voice)");
        ajouter(questions, lecon9,
            "Quelle phrase est correcte au passif, au futur ?",
            new String[] { "The book will written.", "The book will be written.", "The book is will written.", "The book will been written." }, 1,
            "Le passif se forme avec be + past participle. Après un modal comme will, on écrit toujours be : will be written.");
        ajouter(questions, lecon9,
            "Comment dit-on « They gave me a prize » au passif, avec la personne en sujet ?",
            new String[] { "A prize gave me.", "I have gave a prize.", "I was given a prize.", "I am give a prize." }, 2,
            "Give a deux compléments, donc deux passifs. L'anglais préfère mettre la personne en sujet : I was given a prize.");
        ajouter(questions, lecon9,
            "Quelle est la forme du present perfect passif du verbe « write » ?",
            new String[] { "is being written", "was written", "will be written", "has been written" }, 3,
            "Present perfect passif : has been written. Seul be change de temps, le participe reste invariable.");
        ajouter(questions, lecon9,
            "Dans quel cas vaut-il mieux éviter le passif ?",
            new String[] { "Dans la presse", "Quand l'agent est le cœur de l'information", "Dans un règlement", "Dans un compte rendu scientifique" }, 1,
            "Le passif déplace l'attention : si l'auteur de l'action est le cœur de l'information, mieux vaut la voix active.");
        // ----- Malagasy : Ny marina (questions fournies par l'étudiant, reprises telles quelles) -----
        Cours lecon10 = trouverLecon(matieres, contenus, "Malagasy",
            "Ny marina");
        ajouter(questions, lecon10,
            "Inona no atao hoe marina ara-kevi-teny ?",
            new String[] { "Toe-javatra tsy eken'ny besinimaro.", "Toe-javatra eken'ny besinimaro na misy porofo tsy azo lavina.", "Zavatra tsy azo hazavaina.", "Hevitra miankina amin'ny tombontsoan'ny olona iray." }, 1,
            "Dans la leçon : « Ny marina dia ilazana ny toe-javatra iarahan'ny besinimaro manaiky. » et « Ny marina ihany koa dia ilazana ny toe-javatra misy porofo tsy azo lavina »");
        ajouter(questions, lecon10,
            "Inona no dikan'ny hoe « Marim-pototra » ?",
            new String[] { "Zavatra tsy azo antoka.", "Zavatra tsy mitombina.", "Zavatra azo antoka, azo porofoina ary mitombina.", "Zavatra tsy misy porofo." }, 2,
            "Dans la leçon : « Marim-pototra: azo antoka, azo porofoina, mitombina »");
        ajouter(questions, lecon10,
            "Iza amin'ireto no mamaritra tsara ny atao hoe « Olo-marina » ?",
            new String[] { "Olona manara-dalàna, tsy mandainga ary tsy mamitaka.", "Olona manararaotra ny hafa.", "Olona tsy miraharaha ny adidiny.", "Olona tsy mitazona ny teny nomeny." }, 0,
            "Dans la leçon : « Olo-marina: olona manara-dalana, manaraka ny tokony ho izy, tsy mandainga, tsy mamitaka »");
        ajouter(questions, lecon10,
            "Iza amin'ireto no anisan'ny fototra iorenan'ny marina ?",
            new String[] { "Ny fanararaotana ny hafa.", "Ny fanajana ny adidy aman'andraikitra.", "Ny fandikana ny lalàna.", "Ny fanaovana fitaka." }, 1,
            "Dans la leçon, parmi les fondements du vrai (« Fototra iorenan'ny marina ») : « Fanatanterahana ny adidy aman'andraikitra »");

        // ----- Malagasy : Ny rariny (questions fournies par l'étudiant, reprises telles quelles) -----
        Cours lecon11 = trouverLecon(matieres, contenus, "Malagasy",
            "Ny rariny");
        ajouter(questions, lecon11,
            "Inona no atao hoe rariny ara-piarahamonina ?",
            new String[] { "Fametrahana ny tsirairay amin'ny toerana tokony hisy azy arakaraka ny toetrany sy ny zava-bitany.", "Fanomezana tombontsoa ho an'ny olona iray ihany.", "Fanavahana ny olona araka ny hareny.", "Fanaovana izay tian'ny olona tsirairay." }, 0,
            "Dans la leçon : « Fametrahana ny tsirairay amin'ny toerana tokony hisy azy arakaraka ny toetrany, ny zava-bitany »");
        ajouter(questions, lecon11,
            "Inona no atao hoe « Marimaritra iraisana » ?",
            new String[] { "Fanapahan-kevitra manome vahana ny olona iray.", "Fanatsoahana hevitra iray ifanarahana, izay tsy mitongilana na miandany amin'olona iray.", "Fanapahan-kevitra tsy misy fifanarahana.", "Fanaovana zavatra tsy misy antony." }, 1,
            "Dans la leçon : « Marimaritra iraisana : Fanatsoahana hevitra iray ifanarahana izay tsy mitongilana na miandany aminʼny sokajinʼolona na tombontsoanʼolona iray. »");
        ajouter(questions, lecon11,
            "Iza no mametraka ny rariny araka ny fanamarihana ao amin'ny lesona ?",
            new String[] { "Ny ankizy ihany.", "Ny mpivarotra ihany.", "Ny mpitsara, ny fiarahamonina, ny mpitan-kazomanga, ny tangalamena ary ny olo-be.", "Ny mpitondra fanjakana ihany." }, 2,
            "Dans la leçon (FANAMARIHANA) : « Ny mpitsara (fiarahamonina, mpitan-kazomanga, tangalamena, ny olo-be, ... ) no mametraka ny rariny »");
        ajouter(questions, lecon11,
            "Iza amin'ireto no anisan'ny toetry ny rariny ?",
            new String[] { "Samy manana ny rariny ny isam-batan'olona.", "Mitovy foana ny fiheveran'ny olona rehetra ny rariny.", "Mora ajoro foana ny rariny.", "Tsy misy ifandraisany amin'ny fiarahamonina ny rariny." }, 0,
            "Dans la leçon (« Ny toetry ny rariny ») : « Samy manana ny rariny ny isam-batanʼolona »");
    }

    // Retrouve la leçon (le cours) d'une matière à partir de son titre
    private Cours trouverLecon(MatiereService matieres, ContenuService contenus,
                               String nomMatiere, String titre) {
        Matiere matiere = matieres.trouverParNom(nomMatiere);
        Cours lecon = contenus.trouverCours(matiere, titre);
        if (lecon == null) {
            throw new IllegalStateException("Leçon introuvable : " + nomMatiere + " / " + titre);
        }
        return lecon;
    }

    // Crée la question et l'ajoute à la banque
    private void ajouter(QuestionService questions, Cours lecon, String enonce,
                         String[] propositions, int indexBonneReponse, String explication) {
        questions.ajouter(new Question(enonce, propositions, indexBonneReponse, explication, lecon));
    }
}
