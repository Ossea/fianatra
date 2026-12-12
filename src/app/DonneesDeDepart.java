package app;

import model.Cours;
import model.FicheRevision;
import model.Matiere;
import service.ContenuService;
import service.MatiereService;

/**
 * Charge les 6 matières et les leçons (cours et fiches de révision) au démarrage.
 * Les textes viennent des supports de cours fournis : ils sont repris tels quels
 * (le malagasy n'a subi aucune correction).
 * (Au Jour 10, ces données seront enregistrées dans la base SQLite.)
 */
public class DonneesDeDepart {

    // Tous les contenus de Fianatra sont destinés aux élèves de 3ème
    private static final String NIVEAU = "3ème";

    public void charger(MatiereService matieres, ContenuService contenus) {
        // ----- Les 6 matières -----
        Matiere maths = new Matiere("Mathématiques", "Algèbre, géométrie et calcul");
        Matiere francais = new Matiere("Français", "Grammaire, conjugaison et expression écrite");
        Matiere histoGeo = new Matiere("Histoire-Géographie", "Histoire et géographie de Madagascar et du monde");
        Matiere physique = new Matiere("Physique-Chimie", "Électricité, mécanique et chimie de base");
        Matiere malagasy = new Matiere("Malagasy", "Langue et littérature malagasy");
        Matiere anglais = new Matiere("Anglais", "Vocabulaire et grammaire de base");

        matieres.ajouter(maths);
        matieres.ajouter(francais);
        matieres.ajouter(histoGeo);
        matieres.ajouter(physique);
        matieres.ajouter(malagasy);
        matieres.ajouter(anglais);

        // ----- Les leçons : un cours + une fiche de révision par leçon -----
        chargerMathematiques(maths, contenus);
        chargerFrancais(francais, contenus);
        chargerHistoireGeographie(histoGeo, contenus);
        chargerPhysiqueChimie(physique, contenus);
        chargerMalagasy(malagasy, contenus);
        chargerAnglais(anglais, contenus);
    }

    // ----- Mathématiques -----
    private void chargerMathematiques(Matiere matiere, ContenuService contenus) {
        contenus.ajouter(new Cours(
            "Statistiques descriptives et probabilités",
            """
                1. Résumer une série : deux points de vue
                La moyenne est le total partagé équitablement : elle tient compte de toutes les valeurs, donc des extrêmes. La médiane est la valeur qui coupe la série ordonnée en deux moitiés de même effectif : elle ignore les extrêmes. Les deux résument, mais pas la même chose.
                Exemple : série ordonnée de neuf valeurs : 4, 6, 7, 9, 10, 12, 15, 18, 20.
                - La médiane est la 5ème valeur (quatre valeurs la précèdent et quatre la suivent) : c'est 10.
                - La moyenne : 101 / 9 ≈ 11,2.
                - Elles diffèrent parce que les grandes valeurs tirent la moyenne vers le haut.
                Avec un effectif pair, la médiane est la demi-somme des deux valeurs centrales. Dans tous les cas, la série doit être ordonnée avant tout calcul : c'est l'oubli le plus fréquent.
                Exemple : onze salaires, dix à 1 800 € et un seul à 20 000 €. La médiane vaut 1 800 €, la moyenne vaut environ 3 455 € : aucun salarié ne la touche.

                2. Mesurer la dispersion
                Le premier quartile Q1 est la plus petite valeur telle qu'au moins un quart de la série lui soit inférieur ou égal ; le troisième quartile Q3, telle qu'au moins trois quarts le soient. L'écart interquartile Q3 − Q1 mesure l'étalement de la moitié centrale, sans se laisser déformer par les extrêmes.
                Exemple : sur la même série de neuf valeurs, un quart de 9 vaut 2,25 : on prend le rang 3, donc Q1 = 7. Trois quarts de 9 valent 6,75 : on prend le rang 7, donc Q3 = 15. L'écart interquartile vaut 15 − 7 = 8.
                L'étendue est la différence entre la plus grande et la plus petite valeur : ici 20 − 4 = 16. Elle est facile à calculer mais fragile : une seule valeur aberrante la double.
                La boîte à moustaches (ou box-plot) : la boîte contient la moitié centrale de la série, les moustaches vont jusqu'aux extrêmes. Chaque zone du diagramme contient le même quart de l'effectif : sa largeur mesure l'étalement des valeurs, pas leur nombre.

                3. Comparer deux séries
                - Comparer d'abord les positions : deux médianes, ou deux moyennes, mais jamais une médiane avec une moyenne.
                - Comparer ensuite les dispersions : étendue, et surtout écart interquartile.
                - Conclure en une phrase qui dit les deux : « la série B est en moyenne plus haute, mais beaucoup plus dispersée ».
                Piège : un effectif ne se compare qu'à effectif total égal. 30 réussites sur 40 valent mieux que 50 sur 100. Il faut passer aux fréquences relatives : 0,75 contre 0,50.

                4. Probabilités : ce qui n'est pas encore arrivé
                La probabilité d'un événement est un nombre compris entre 0 et 1 : 0 pour l'impossible, 1 pour le certain. Dans une situation d'équiprobabilité, elle vaut le nombre de cas favorables divisé par le nombre de cas possibles.
                Exemple : une urne contient 5 boules rouges et 3 bleues, indiscernables au toucher.
                - P(rouge) = 5 / 8 = 0,625.
                - P(bleue) = 1 − 0,625 = 0,375, car P(contraire) = 1 − P(événement).
                Une probabilité de 1,5 ou de −0,2 est impossible : c'est une erreur de calcul. La somme des probabilités de toutes les issues d'une expérience vaut 1.

                5. Fréquence et probabilité
                La fréquence relative d'une valeur est son effectif divisé par l'effectif total : un nombre entre 0 et 1, souvent exprimé en pourcentage. Elle se lit après coup, sur des résultats observés ; la probabilité, elle, se prononce avant.
                Loi des grands nombres : quand on répète une expérience un grand nombre de fois, la fréquence observée d'un événement se rapproche de sa probabilité. Exemple : 210 « pile » sur 400 lancers donnent f = 210 / 400 = 0,525, proche de 0,5 sans l'atteindre.
                Deux façons d'obtenir une probabilité :
                - l'approche classique la calcule avant l'expérience, en dénombrant des cas équiprobables (un dé équilibré) ;
                - l'approche fréquentiste l'estime après, à partir des fréquences observées sur un grand nombre de répétitions. Elle est la seule possible quand l'équiprobabilité n'est pas garantie (une punaise, un dé pipé).
                Exemple : une punaise retombe 310 fois pointe en haut sur 500 lancers. On estime la probabilité à 310 / 500 = 0,62 environ.

                6. Les pièges qui coûtent des points
                - Prendre pour médiane la valeur du milieu d'une liste non rangée. Il faut ranger d'abord. Pour un effectif impair n, la médiane est le terme de rang (n + 1) / 2.
                - Croire que « pile » est plus probable après cinq « face » : la pièce n'a pas de mémoire, la probabilité du prochain tirage est la même qu'au premier.
                - Compter les catégories au lieu des objets : dans une urne de trois boules rouges et une verte, P(rouge) = 3 / 4, pas 1 / 2.
                - Croire qu'une boîte plus large contient plus de valeurs.""",
            NIVEAU, matiere));

        contenus.ajouter(new FicheRevision(
            "Statistiques descriptives et probabilités",
            """
                La série doit être ordonnée avant tout calcul de médiane ou de quartile.
                La moyenne subit les valeurs extrêmes, la médiane les ignore.
                L'écart interquartile (Q3 − Q1) mesure la moitié centrale ; l'étendue subit les extrêmes.
                Une probabilité est toujours comprise entre 0 et 1. P(contraire) = 1 − P(événement).
                Équiprobabilité : probabilité = cas favorables / cas possibles. On dénombre des objets, pas des catégories.
                Loi des grands nombres : la fréquence observée se rapproche de la probabilité, sans jamais garantir un résultat.
                La fréquence relative se lit après l'expérience ; la probabilité se prononce avant.
                Boîte à moustaches et box-plot désignent le même diagramme.""",
            NIVEAU, matiere, "moyenne, médiane, quartile, écart interquartile, étendue, probabilité, fréquence, équiprobabilité"));

        contenus.ajouter(new Cours(
            "Le théorème de Thalès et sa réciproque",
            """
                1. Reconnaître la configuration
                Le théorème de Thalès s'applique à deux droites sécantes coupées par deux droites parallèles. Il faut les deux conditions : sécantes, et parallèles. Le parallélisme doit être donné ou démontré : un dessin qui « ressemble » à la configuration ne suffit pas.
                Il n'y a que deux configurations : la configuration « triangle » (le sommet commun A est en dehors des parallèles) et la configuration « papillon » (le sommet commun A est entre les parallèles). Le théorème est le même et s'écrit de la même façon.
                Thalès ne calcule jamais avec un angle. Un angle droit et pas de parallèles : c'est Pythagore.

                2. Le théorème
                Si (MN) est parallèle à (BC), alors les trois rapports sont égaux :
                AM / AB = AN / AC = MN / BC
                Chaque fraction porte le petit segment en haut et le grand en bas, et les deux viennent du même côté de la figure. Les trois longueurs du petit triangle sont AM, AN, MN ; celles du grand sont AB, AC, BC, dans le même ordre. On ne mélange jamais deux colonnes.
                Écrire les trois rapports en entier avant de remplacer par des nombres, même si l'on n'en utilise que deux.

                Exemple (calculer une longueur) : (MN) est parallèle à (BC), avec AM = 6, AB = 8, AC = 12 et BC = 10 (en cm).
                - AN / AC = AM / AB donc AN = 12 × 6 / 8 = 9 cm.
                - MN / BC = AM / AB donc MN = 10 × 6 / 8 = 7,5 cm.

                Exemple (configuration papillon) : (MB) et (NC) se coupent en A, et (MN) est parallèle à (BC). On donne AM = 4, AN = 5, AB = 6 et MN = 3,5 (en cm). Calculer AC et BC.
                - AM / AB = 4 / 6 = 2 / 3 : le petit vaut les deux tiers du grand, donc le grand vaut 3 / 2 du petit.
                - AC = 5 × 3 / 2 = 7,5 cm.
                - BC = 3,5 × 3 / 2 = 5,25 cm.

                3. La réciproque : démontrer un parallélisme
                Si les points A, M, B et A, N, C sont alignés dans le même ordre et si AM / AB = AN / AC, alors (MN) est parallèle à (BC).
                Exemple : AM = 6, AB = 8, AN = 9, AC = 12. Premier rapport : 6 / 8 = 0,75. Second rapport : 9 / 12 = 0,75. Les rapports sont égaux : (MN) est parallèle à (BC).
                Autre exemple : AM = 4, AB = 6, AN = 5, AC = 8. Les rapports sont 4 / 6 et 5 / 8. Le rapport 4 / 6 n'est pas décimal : on compare par le produit en croix, sans arrondir. 4 × 8 = 32 et 6 × 5 = 30. Les deux produits diffèrent : les droites ne sont pas parallèles.
                Les deux rapports se calculent séparément puis se comparent : poser l'égalité d'emblée reviendrait à supposer vrai ce qu'on veut démontrer.

                4. Agrandissement et réduction
                Un agrandissement ou une réduction de coefficient k multiplie toutes les longueurs par k, les aires par k² et les volumes par k³.
                Exemple : une figure de 15 cm de côté et 40 cm² d'aire est réduite au coefficient 0,6. Le côté devient 15 × 0,6 = 9 cm. L'aire devient 40 × 0,6² = 40 × 0,36 = 14,4 cm².

                5. Les pièges
                - Écrire AM / AB = AN / CN : le rapport se prend toujours entre un petit segment et le grand segment entier, jamais entre deux morceaux.
                - Mettre en croix des segments qui ne viennent pas des bons triangles : les deux petits segments doivent être tous les deux au-dessus des barres de fraction.
                - Conclure « les rapports sont égaux, donc parallèles » sans dire que les points sont alignés dans le même ordre : le mot « alignés » doit apparaître avant « donc ».
                - Appliquer le théorème parce que la figure « ressemble » à la configuration : le parallélisme doit être écrit dans l'énoncé, codé sur la figure ou démontré.
                - Arrondir un rapport (6 / 4 ≈ 0,67 puis 5 ÷ 0,67 ≈ 7,46 au lieu de 7,5) : si le rapport n'est pas décimal, garder la fraction. On n'arrondit que la réponse finale.""",
            NIVEAU, matiere));

        contenus.ajouter(new FicheRevision(
            "Le théorème de Thalès et sa réciproque",
            """
                Thalès exige deux droites sécantes coupées par deux parallèles : les deux conditions, pas une.
                Si (MN) // (BC) : AM / AB = AN / AC = MN / BC. Les rapports se prennent du sommet commun vers le segment entier.
                La réciproque démontre un parallélisme : on calcule les deux rapports séparément, puis on compare, après avoir dit que les points sont alignés dans le même ordre.
                Un coefficient k multiplie les longueurs par k, les aires par k² et les volumes par k³.
                Un parallélisme lu sur un dessin n'est jamais une donnée.""",
            NIVEAU, matiere, "Thalès, parallèles, sécantes, rapports, réciproque, agrandissement, coefficient"));
    }

    // ----- Français -----
    private void chargerFrancais(Matiere matiere, ContenuService contenus) {
        contenus.ajouter(new Cours(
            "Le lexique",
            """
                1. Champ lexical
                C'est l'ensemble de mots qui recouvre la même idée, la même notion et qui évoque un même domaine de la réalité.
                Exemple : champ lexical de l'école : élèves, professeur, tableau noir, tables et banc.

                2. Champ sémantique
                C'est l'ensemble des sens pris par un seul mot.
                Exemple : champ sémantique du mot « son » :
                - Son : sensation auditive, bruit, volume, intensité, sonore d'un appareil.
                - Son : enveloppe de graine.
                - Son : adjectif possessif de 3ème personne.

                3. Synonyme
                Ce sont des mots ou des expressions de même idée, de même sens ou de même signification.
                Exemples : étudier = apprendre, s'intéresser ; détester = haïr ; vaste (adjectif) = spacieux, grand, large, énorme.

                4. Antonyme
                Ce sont des mots de sens contraires.
                Exemples : joli(e) ≠ laid(e) ; grand ≠ petit ; aimer ≠ détester.

                5. Homonyme
                Ce sont des mots qui ont la même prononciation mais un sens et une orthographe différents.
                Exemples : son : sont ; sang : sans, cent, s'en, sent...

                6. Famille de mots
                C'est l'ensemble des mots qui viennent d'une même racine ou radical.

                7. Mots dérivés
                Ce sont des mots formés à l'aide d'un préfixe ou d'un suffixe ajouté à un radical.
                - Préfixe (placé avant le radical) : défaire.
                - Suffixe (placé après le radical) : chaton.
                Exemple : terre : {terrain, territoire, terrasse, enterrer, enterrement}.

                8. Mots composés
                Ce sont des mots formés de deux ou plusieurs mots qui existent déjà, réunis par un trait d'union, par soudure ou par un simple espace.
                Exemples : grand-mère, pomme de terre, portemanteau.""",
            NIVEAU, matiere));

        contenus.ajouter(new FicheRevision(
            "Le lexique",
            """
                Champ lexical : plusieurs mots autour d'une même idée. Champ sémantique : plusieurs sens d'un seul mot.
                Synonymes : sens proche. Antonymes : sens contraires.
                Homonymes : même prononciation, orthographe et sens différents.
                Famille de mots : mots qui viennent d'un même radical.
                Mot dérivé = préfixe et/ou suffixe + radical. Mot composé = deux mots existants réunis.""",
            NIVEAU, matiere, "champ lexical, champ sémantique, synonyme, antonyme, homonyme, famille de mots, préfixe, suffixe, mot composé"));

        contenus.ajouter(new Cours(
            "La conjugaison : modes et valeurs de temps",
            """
                1. Le mode
                Le mode est la manière de présenter l'action ou l'état que le verbe exprime.
                Il y a six modes qui sont répartis en deux grands groupes :
                - Les modes personnels : indicatif, impératif, conditionnel et subjonctif.
                - Les modes impersonnels : infinitif, participe, gérondif.

                2. Les temps
                Le temps est une modification de la forme du verbe qui sert à exprimer un rapport de temps (passé, présent, futur).
                Il indique à quelle époque se rapporte l'action.

                3. Valeurs du mode indicatif
                L'indicatif est le mode des faits certains. Il indique du fait réel (mode de la réalité).
                Exemple : la terre est ronde.

                a) Le présent
                Il exprime :
                - Une action qui se fait au moment précis où l'on parle.
                - Un fait habituel, une idée générale.
                - Un futur proche. Exemple : je pars demain.

                b) L'imparfait
                Il exprime :
                - Une description. Exemple : le ciel était bleu.
                - Une habitude ou une répétition. Exemple : chaque soir, je faisais mes devoirs.
                - Une action secondaire, à l'arrière-plan du récit. Exemple : Léa faisait la vaisselle lorsque son téléphone sonna.

                c) Le passé simple
                - Il exprime un fait complètement fini.
                - Une succession d'actions dans le passé (temps de récit).
                - Un fait bref et soudain par rapport aux autres.

                d) Le futur simple
                - Il exprime les faits d'avenir.
                - Un ordre, un conseil, une recommandation.
                - Une affirmation atténuée (forme de politesse).
                  Exemple : je vous prierai de m'écrire.

                e) Le passé composé
                - Il exprime le résultat d'une action terminée mais qui se rattache au présent.
                  Exemple : j'ai commencé mon travail, en ce moment il se continue.
                - Une action passée sans précision de la date.
                  Exemple : j'ai gagné un tournoi de pétanque.

                4. Valeurs du mode subjonctif
                - Il exprime l'idée d'incertitude et de possibilité.
                  Exemple : je désire qu'il soit là.
                - Un ordre, une défense à la 3ème personne.
                  Exemple : qu'il parte vite !
                - Un souhait, une prière.
                  Exemple : que Dieu vous bénisse, garde !

                5. Valeurs du mode impératif
                - Il exprime essentiellement un ordre, un conseil et une défense.
                  Exemples : marchez lentement ! Ne me touche pas.
                - Une invitation mais parfois un souhait, une prière.
                  Exemple : ralentir, école !
                - Entrez sans frappez !

                6. Valeurs du mode conditionnel
                - Il exprime une idée dont la réalisation dépend d'une condition : la subordonnée est introduite généralement avec « si ».
                  Exemple : j'aimerais s'il m'aimait.
                - Une atténuation, une politesse.
                - Un désir, un regret, une possibilité éventuelle.
                  Exemple : si j'étais riche, j'achèterais une voiture.""",
            NIVEAU, matiere));

        contenus.ajouter(new FicheRevision(
            "La conjugaison : modes et valeurs de temps",
            """
                Indicatif : mode des faits certains. Subjonctif : incertitude, possibilité, souhait. Impératif : ordre, conseil, défense. Conditionnel : condition, politesse, regret.
                Imparfait : description, habitude, action secondaire. Passé simple : action brève, soudaine, au premier plan.
                Passé composé : action passée liée au présent. Futur simple : fait d'avenir, conseil, politesse.
                Présent : au moment où l'on parle, fait habituel, idée générale, futur proche.""",
            NIVEAU, matiere, "mode, temps, indicatif, subjonctif, impératif, conditionnel, imparfait, passé simple, passé composé, futur simple"));
    }

    // ----- Histoire-Géographie -----
    private void chargerHistoireGeographie(Matiere matiere, ContenuService contenus) {
        contenus.ajouter(new Cours(
            "La Guerre froide",
            """
                Pendant quarante-cinq ans, les deux plus grandes puissances du monde ne se sont jamais affrontées directement. Elles ont pourtant armé, financé et menacé sans relâche, jusqu'à passer à quelques jours d'une guerre nucléaire.

                1. Deux vainqueurs qui deviennent deux adversaires
                La Guerre froide est l'affrontement, de 1947 à 1991, entre les USA et l'URSS, sans guerre déclarée entre eux. Il oppose deux modèles : d'un côté la démocratie libérale, les élections pluralistes et l'économie de marché ; de l'autre le parti unique, l'économie planifiée et la propriété collective des moyens de production.
                Un bloc est un ensemble d'États rangés derrière l'une des deux puissances, par choix, par intérêt ou par contrainte.
                - Le bloc occidental s'organise autour du plan Marshall (une aide économique américaine) et de l'OTAN, alliance militaire née en 1949.
                - Le bloc soviétique répond par le Kominform, le Comecon puis le pacte de Varsovie en 1955.
                - Un troisième ensemble refusera de choisir : le non-alignement.
                Le monde ainsi partagé est dit bipolaire : deux pôles, et presque rien entre les deux. Il est coupé par ce que Churchill appelle en 1946 le « rideau de fer », une frontière fermée qui traverse l'Europe du nord au sud et sépare l'Allemagne, et Berlin, en deux.

                2. Les crises : là où la Guerre froide devient visible
                Berlin, ville-symbole : la crise s'y rejoue trois fois (1948, 1961, 1989).
                - 1948 : l'URSS bloque les accès terrestres à Berlin-Ouest. Les Occidentaux ravitaillent la ville par un pont aérien pendant près d'un an, et le blocus est levé.
                - 1961 : l'hémorragie migratoire vers l'Ouest devient insoutenable pour la RDA : le mur de Berlin est construit en une nuit. Il coupe la ville pendant vingt-huit ans.
                - 1989 : l'ouverture du mur ne résulte pas d'une guerre mais d'un effondrement politique intérieur. Elle précède de deux ans la disparition de l'URSS.
                Cuba, octobre 1962 : la crise la plus dangereuse.
                - L'URSS installe des missiles nucléaires à Cuba, à quelques centaines de kilomètres des côtes américaines.
                - Kennedy impose un blocus naval de l'île. Pendant treize jours, les deux marines se font face.
                - Khrouchtchev retire les missiles ; en contrepartie, les États-Unis s'engagent à ne pas envahir Cuba et retirent discrètement leurs missiles de Turquie.
                - Les deux camps installent ensuite un téléphone rouge : la crise a montré que l'absence de communication directe était le vrai danger. La crise se termine par un recul mutuel et le début d'une détente.
                La course aux armements est la surenchère continue des deux camps en armes nucléaires et en moyens de les envoyer. Chacun peut détruire l'autre et donc aucun n'attaque : c'est l'équilibre de la terreur. La conquête spatiale en est le prolongement, du premier satellite soviétique en 1957 aux pas américains sur la Lune en 1969.
                Piège : croire que la Guerre froide fut une période sans combats. « Froide » qualifie la relation entre les deux Grands, pas le monde. Les affrontements ont eu lieu par pays interposés : Corée, Vietnam, Afghanistan, et de nombreux conflits d'Afrique et d'Amérique latine.

                3. Les phases du conflit
                Quatre temps se distinguent :
                - La formation des blocs de 1947 à 1953 : doctrine Truman, plan Marshall, OTAN, guerre de Corée.
                - La détente des années 1960 et 1970, avec les accords de limitation des armements.
                - La reprise des tensions au tournant des années 1980, autour de l'Afghanistan et des euromissiles.
                - L'effondrement de 1989 à 1991.
                Arrivé au pouvoir en 1985, Gorbatchev engage deux réformes : la glasnost (transparence de l'information) et la perestroïka (restructuration de l'économie). Elles libèrent des contestations qu'il ne contrôle plus. Les démocraties populaires basculent en 1989, l'Allemagne se réunifie en 1990, et l'URSS se dissout le 25 décembre 1991, sans qu'une seule bataille ait opposé les deux blocs.""",
            NIVEAU, matiere));

        contenus.ajouter(new FicheRevision(
            "La Guerre froide",
            """
                Guerre froide : 1947-1991, USA contre URSS, sans affrontement direct entre eux.
                Deux modèles : démocratie libérale et marché, parti unique et économie planifiée.
                Deux alliances : l'OTAN en 1949, le pacte de Varsovie en 1955.
                Un monde bipolaire, coupé par le « rideau de fer » qui traverse l'Europe.
                « Froide » entre les Grands, brûlante ailleurs : Corée, Vietnam, Afghanistan.
                Berlin : blocus en 1948, mur de Berlin en 1961, ouverture en 1989.
                Cuba, 1962 : la crise la plus dangereuse, dénouée par un recul mutuel.
                Course aux armements, équilibre de la terreur : l'attaque directe devient irrationnelle.
                Les non-alignés, à partir de Bandung en 1955, refusent de choisir un camp.
                Gorbatchev, 1985 : glasnost et perestroïka. 1989 : le mur s'ouvre. 1991 : l'URSS disparaît.""",
            NIVEAU, matiere, "Guerre froide, bloc, OTAN, pacte de Varsovie, rideau de fer, Berlin, Cuba, Gorbatchev"));

        contenus.ajouter(new Cours(
            "Les deux guerres mondiales",
            """
                En 1914, les états-majors prévoient une guerre de quelques semaines. Elle durera quatre ans et engloutira les économies, les civils et les empires.

                1. Ce que « guerre totale » veut dire
                Une guerre totale mobilise toutes les ressources d'un pays et efface la frontière entre le front et l'arrière. Elle est :
                - militaire : des armes nouvelles, produites en série ;
                - économique : l'industrie entière reconvertie ;
                - humaine : les femmes remplacent les hommes aux champs et à l'usine, les colonies fournissent des soldats ;
                - idéologique : la propagande enrôle les esprits.
                Les civils cessent d'être des spectateurs : ils deviennent une cible. C'est la simultanéité de ces quatre mobilisations qui fait la guerre totale.

                2. La Première Guerre mondiale (1914-1918)
                Le conflit se déroule en trois temps : une guerre de mouvement en 1914 ; une guerre de position de 1915 à 1917, celle des tranchées ; puis un retour au mouvement en 1918, que l'entrée en guerre des États-Unis et l'épuisement allemand font pencher d'un côté.
                La tranchée est un fossé creusé et fortifié où les soldats vivent des mois durant, séparés de l'ennemi par quelques centaines de mètres de « no man's land ». Le bombardement d'artillerie cause la majorité des pertes.
                Verdun (février-décembre 1916) est le symbole de la guerre d'usure : des pertes immenses pour un front qui ne bouge pas. Presque toutes les divisions françaises y passent, ce qui explique sa place dans la mémoire nationale.
                À l'arrière, les femmes entrent massivement dans les usines d'armement, les colonies fournissent des soldats et des travailleurs, l'État emprunte, rationne et censure.
                Signé le 28 juin 1919, le traité de Versailles met fin à l'état de guerre avec l'Allemagne. Il lui impose des pertes territoriales, une limitation militaire sévère, de lourdes réparations financières, et l'article 231 qui lui attribue la responsabilité de la guerre. Négocié sans l'Allemagne, il est perçu là-bas comme un « diktat ».
                Piège : confondre l'armistice du 11 novembre 1918 et le traité de Versailles de 1919. Un armistice suspend les combats ; un traité de paix règle les conditions et met fin juridiquement à la guerre.

                3. L'entre-deux-guerres et la montée du nazisme
                Le nazisme est l'idéologie du parti d'Adolf Hitler, au pouvoir en Allemagne à partir de 1933. Il repose sur un racisme hiérarchisant les êtres humains, un antisémitisme, la conquête d'un espace vital à l'Est et le culte d'un chef unique. La crise économique de 1929 et le ressentiment né de 1919 en ont fait le lit.
                Un régime totalitaire se reconnaît à cinq traits :
                - un parti unique ;
                - un chef au pouvoir sans contrepoids ;
                - une idéologie officielle obligatoire ;
                - un contrôle de toute la société (presse, école, jeunesse, loisirs) ;
                - une terreur policière contre tout opposant.
                Nazisme, fascisme italien et stalinisme partagent cette architecture.

                4. La Seconde Guerre mondiale (1939-1945)
                C'est une guerre d'anéantissement. Elle se mène par la Blitzkrieg (la guerre éclair, chars et aviation coordonnés) puis par des bombardements de villes entières, et elle s'accompagne d'un projet d'extermination. Les civils y sont plus nombreux à mourir que les soldats.
                La Shoah est l'extermination systématique des Juifs d'Europe par le régime nazi : exclusion par les lois, concentration dans des ghettos, fusillades massives, puis déportation vers des centres de mise à mort équipés de chambres à gaz. Environ six millions de Juifs sont assassinés. Les Tsiganes sont visés par un projet comparable.
                Piège : employer indifféremment « camp de concentration » et « camp d'extermination ». Un camp de concentration enferme, exploite par le travail et tue par épuisement ; un centre de mise à mort est conçu pour assassiner à l'arrivée.
                La résistance désigne l'ensemble des actions menées contre l'occupant et contre le régime de Vichy. Elle est d'abord le fait d'une minorité que Jean Moulin unifie en 1943 au sein du Conseil national de la Résistance.
                Les trois dates de la fin du conflit en Europe :
                - 6 juin 1944, le D-Day : le débarquement allié en Normandie ouvre un second front à l'Ouest.
                - 25 août 1944 : Paris est libéré.
                - 8 mai 1945 : la capitulation sans condition de l'Allemagne met fin à la guerre en Europe. Le conflit se poursuit jusqu'au 2 septembre en Asie.

                5. Analyser un document en histoire
                1. Identifier la nature du document : photographie, affiche de propagande, extrait de traité, témoignage.
                2. Nommer l'auteur et la date.
                3. Dire à qui le document s'adressait et dans quelle intention il a été produit.
                4. Prélever ce que le document montre, en citant précisément.
                5. Confronter ce prélèvement aux connaissances du cours, et dire ce que le document ne montre pas.""",
            NIVEAU, matiere));

        contenus.ajouter(new FicheRevision(
            "Les deux guerres mondiales",
            """
                Guerre totale : mobilisation militaire, économique, humaine et idéologique, les quatre à la fois.
                1914-1918 : mouvement, puis tranchées, puis retour au mouvement en 1918.
                Verdun, 1916 : dix mois, un front qui ne bouge pas, symbole de la guerre d'usure.
                11 novembre 1918 : armistice. 28 juin 1919 : traité de Versailles. Deux choses différentes.
                Nazisme : racisme, antisémitisme, espace vital, culte du chef, au pouvoir en 1933.
                Cinq traits du totalitarisme : parti unique, chef, idéologie, contrôle de la société, terreur.
                1939-1945 : guerre d'anéantissement, Blitzkrieg puis bombardements.
                Shoah : exclusion, ghettos, fusillades, centres de mise à mort, environ six millions de morts.
                Camp de concentration et centre de mise à mort sont différents : enfermer et exploiter, ou tuer à l'arrivée.
                Résistance : unifiée en 1943 par Jean Moulin au sein du CNR.
                D-Day le 6 juin 1944, Paris libéré le 25 août, capitulation allemande le 8 mai 1945.""",
            NIVEAU, matiere, "guerre totale, tranchées, Verdun, Versailles, nazisme, totalitarisme, Shoah, Résistance"));
    }

    // ----- Physique-Chimie -----
    private void chargerPhysiqueChimie(Matiere matiere, ContenuService contenus) {
        contenus.ajouter(new Cours(
            "Introduction à la chimie organique",
            """
                Le carbone a la propriété rare de former quatre liaisons et de s'enchaîner avec lui-même, en chaînes, en boucles, en ramifications. De là viennent les millions de molécules du vivant et de l'industrie.

                1. Ce qu'est une molécule organique
                Une molécule organique est une molécule bâtie sur un squelette d'atomes de carbone, auxquels s'attachent surtout des atomes d'hydrogène, et souvent d'oxygène ou d'azote.
                Dans une molécule, un atome de carbone établit toujours 4 liaisons, un atome d'oxygène 2, et un atome d'hydrogène 1. Cette règle permet de contrôler n'importe quelle formule développée.
                Attention : toute molécule contenant du carbone n'est pas organique. Le dioxyde de carbone, le monoxyde de carbone et les carbonates (le calcaire) contiennent du carbone mais relèvent de la chimie minérale. Ce qui fait l'organique, c'est la chaîne carbonée.

                2. Les alcanes, la famille la plus simple
                Un alcane est une molécule formée uniquement de carbone et d'hydrogène (c'est un hydrocarbure) dont tous les atomes de carbone sont reliés entre eux par des liaisons simples. Une seule formule les décrit tous : CnH2n+2, où n est le nombre d'atomes de carbone.
                Les quatre premiers alcanes portent des noms à connaître : méthane (1 C, CH4), éthane (2 C, C2H6), propane (3 C, C3H8), butane (4 C, C4H10). Ensuite : pentane, hexane, heptane, octane. Tous se terminent par -ane.
                Écrire la formule d'un alcane, par exemple le propane :
                1. Lire le préfixe : prop- signifie trois carbones.
                2. Appliquer la formule générale : 2 × 3 + 2 = 8 hydrogènes.
                3. Formule brute (elle compte les atomes) : C3H8.
                4. Formule développée : aligner les carbones, les relier par des liaisons simples, compléter chaque carbone jusqu'à quatre liaisons avec des hydrogènes.
                Piège : confondre formule brute et formule développée. La formule brute compte les atomes sans dire comment ils sont reliés ; la formule développée montre les liaisons. « Donner la formule brute » attend des symboles et des indices ; « représenter la formule développée » attend un schéma avec tous les traits.

                3. La combustion complète d'un alcane
                Lorsqu'un alcane brûle en présence de dioxygène en quantité suffisante, la combustion est dite complète : elle produit du dioxyde de carbone et de l'eau, et elle libère de l'énergie.
                alcane + dioxygène → dioxyde de carbone + eau
                Équilibrer la combustion du méthane :
                1. CH4 + O2 → CO2 + H2O.
                2. Le carbone est équilibré : un à gauche, un à droite.
                3. Hydrogènes : 4 à gauche, 2 à droite. On place un 2 devant l'eau.
                4. Oxygènes : à droite, 2 + 2 × 1 = 4. On place un 2 devant le dioxygène.
                5. Équation équilibrée : CH4 + 2 O2 → CO2 + 2 H2O. Contrôle : 1 carbone, 4 hydrogènes, 4 oxygènes de chaque côté.
                Piège : équilibrer en changeant les indices. Changer un indice change la molécule. Équilibrer, c'est ajuster les nombres écrits devant les formules, jamais les indices.

                4. La conservation de la masse
                Au cours d'une transformation chimique, les atomes se réorganisent mais ne disparaissent ni n'apparaissent. La masse des réactifs consommés est égale à la masse des produits formés (Lavoisier, 1789).
                Exemple : on brûle 16 g de méthane. La combustion consomme 64 g de dioxygène et produit 44 g de dioxyde de carbone. Masse totale engagée : 16 + 64 = 80 g. Masse d'eau formée : 80 − 44 = 36 g.

                5. Combustion incomplète et risque
                Quand le dioxygène manque (appareil mal réglé, pièce non ventilée), la combustion est incomplète. Elle produit du monoxyde de carbone et des particules de carbone qui donnent une flamme jaune et fumeuse, au lieu de la flamme bleue d'une combustion complète.
                Le monoxyde de carbone est incolore, inodore et mortel : il se fixe sur l'hémoglobine à la place du dioxygène. Un chauffe-eau à gaz exige une ventilation qu'on ne bouche jamais, et un barbecue ne s'utilise pas à l'intérieur.
                Deux tests identifient les produits d'une combustion :
                - l'eau de chaux se trouble en présence de dioxyde de carbone ;
                - le sulfate de cuivre anhydre, blanc, bleuit en présence d'eau.

                6. Pétrole et énergies fossiles
                Le pétrole, le gaz naturel et le charbon sont des énergies fossiles : ils proviennent de matière organique enfouie et transformée sur des millions d'années. Ce sont des ressources non renouvelables à l'échelle humaine, et leur combustion libère du dioxyde de carbone, gaz à effet de serre.""",
            NIVEAU, matiere));

        contenus.ajouter(new FicheRevision(
            "Introduction à la chimie organique",
            """
                Organique = une chaîne carbonée. Le dioxyde de carbone et les carbonates sont minéraux.
                Un carbone fait 4 liaisons, un oxygène 2, un hydrogène 1.
                Alcane : CnH2n+2. Méthane, éthane, propane, butane, puis pentane, hexane, heptane, octane.
                Combustion complète : alcane + dioxygène → dioxyde de carbone + eau.
                Équilibrer : changer les nombres devant les formules, jamais les indices.
                Conservation de la masse : masse des réactifs = masse des produits (Lavoisier).
                Eau de chaux qui se trouble : dioxyde de carbone. Sulfate de cuivre anhydre qui bleuit : eau.
                Flamme jaune et fumeuse : combustion incomplète, monoxyde de carbone, incolore, inodore, mortel.
                Énergies fossiles : non renouvelables, leur combustion libère du dioxyde de carbone.""",
            NIVEAU, matiere, "chimie organique, alcane, combustion, conservation de la masse, monoxyde de carbone, énergie fossile"));
    }

    // ----- Malagasy -----
    private void chargerMalagasy(Matiere matiere, ContenuService contenus) {
        contenus.ajouter(new Cours(
            "Ny marina",
            """
                1. Famaritana
                1.1 Ara-piforonan-teny
                Avy amin'ny fototeny hoe "arina", izay enti-milaza fijoro na fitraka, fipetraka tsara tsy mihilana na mirona ny hoe marina, izany hoe ilay tena izy, mifanaraka aminʼny zava-misy, tsy nanampiana na nanesorana na namboamboarina.
                1.2 Ara-kevi-teny
                Ny marina dia ilazana ny toe-javatra iarahan'ny besinimaro manaiky.
                Ny marina ihany koa dia ilazana ny toe-javatra misy porofo tsy azo lavina
                Ny marina dia ilazana zavatra maharesy lahatra na dia tsy ahitana porofo aza: ohatra ny finoana
                1.3 Andian-teny ahitana ny hoe marina
                - Marin-drano : mitovy tantana, tsy misy avo sy iva
                - Marin-tampona : vohitra na havoana na tendrombohitra mitovy tantana ny tampony
                - Tany marina : toerana tsy mikitoantoana, tsy misy avo sy iva
                - Marin-toerana : mahazo toerana tsara, tsy mihozongozona, mijoro tsara tsy mihilana
                - Marim-pototra: azo antoka, azo porofoina, mitombina
                - Filaza marina: izay fanambaran-kevitra na toe-javatra araka izay tena nitranga, tsy analana, tsy anampiana, tsy azo hozongozonina, mifanohitra aminʼny lainga sy ny fitaka;
                - Hevitra marina: hevitra ekenʼny saina mieritreritra sy mandanjalanja, azo porofoina, mitombina, mifanohitra aminʼny hevi-diso;
                - Olo-marina: olona manara-dalana, manaraka ny tokony ho izy, tsy mandainga, tsy mamitaka, mihaino ny feonʼny fieritreretana, azo itokisana, mahay mitsara tena, tsy miangatra, mitazona ny teny omeny.
                2. Fototra iorenan'ny marina
                - Fanarahana ny lalàna ifampifehezana
                - Marina miorina amin'ny fifanarahana
                - Fanaporofoana (ara-tsaina, ara-tsiantsa)
                - Marina miorina amin'ny finoana (fandresen-dahatra tsy misy porofo)
                - Fanajana ny anjara toeran'ny tena eo anivon'ny rafi-piarahamonina
                - Fanatanterahana ny adidy aman'andraikitra
                - Fiarovana ny aina""",
            NIVEAU, matiere));

        contenus.ajouter(new FicheRevision(
            "Ny marina",
            """
                2. Fototra iorenan'ny marina
                - Fanarahana ny lalàna ifampifehezana
                - Marina miorina amin'ny fifanarahana
                - Fanaporofoana (ara-tsaina, ara-tsiantsa)
                - Marina miorina amin'ny finoana (fandresen-dahatra tsy misy porofo)
                - Fanajana ny anjara toeran'ny tena eo anivon'ny rafi-piarahamonina
                - Fanatanterahana ny adidy aman'andraikitra
                - Fiarovana ny aina""",
            NIVEAU, matiere, "marina, famaritana, fototra"));

        contenus.ajouter(new Cours(
            "Ny rariny",
            """
                1. Famaritana
                1.1 Ara-piforonan-teny
                Avy amin'ny fototeny hoe "rary", ahazoana ny sampan-teny hoe mandrary ny rariny, izany hoe, fandaminana sy fandaharana ny akora (kofehy na singanʼahitra na hisatra na zavatra hafa arakaraka ny velarany, ny hateviny, ny lokony, ... ), amin'ny toerana tokony hisy azy mba hahazoana zavatra mirindra toy ny tsihy, satroka, harona, kitapo, ...
                1.2 Ara-piarahamonina
                - Fametrahana ny tsirairay amin'ny toerana tokony hisy azy arakaraka ny toetrany, ny zava-bitany, ny fahaizany, ny taonany, ny toerana, ny fotoana, ... ny rariny mba hisianʼny filaminana.
                - Lamim-pifandraisana apetraky ny mpiara-belona avy aminʼny fanehoan'ny tsirairay ny marina ao aminy avy ny rariny.
                2. Endrika isehoan'ny rariny
                > Marimaritra iraisana : Fanatsoahana hevitra iray ifanarahana izay tsy mitongilana na miandany aminʼny sokajinʼolona na tombontsoanʼolona iray.
                > Ny tandrify ny tsirairay araka ny toerana misy azy : Fahafantarana ny marina alohanʼny hamaritana ny rariny: "I Fara anie ka mbola kely ... Ny ronono no sakafo sahaza ny vavoniny." Jean NARIVONY
                > Lalàna ampiharina : Fifehezana ny fiarahamonina mba tsy hanaotao foana.
                FANAMARIHANA
                - Tsy mitovy ny fiheveran'ny tsirairay ny atao hoe rariny
                - Ny mpitsara (fiarahamonina, mpitan-kazomanga, tangalamena, ny olo-be, ... ) no mametraka ny rariny
                - Ilaina ny mametraka ny antsoina hoe rariny voafetra (hitsiny)
                3. Ny toetry ny rariny
                Samy manana ny rariny ny isam-batanʼolona
                Sarotra ajoro
                Fisaka ny rariny""",
            NIVEAU, matiere));

        contenus.ajouter(new FicheRevision(
            "Ny rariny",
            """
                FANAMARIHANA
                - Tsy mitovy ny fiheveran'ny tsirairay ny atao hoe rariny
                - Ny mpitsara (fiarahamonina, mpitan-kazomanga, tangalamena, ny olo-be, ... ) no mametraka ny rariny
                - Ilaina ny mametraka ny antsoina hoe rariny voafetra (hitsiny)""",
            NIVEAU, matiere, "rariny, fanamarihana, mpitsara"));
    }

    // ----- Anglais -----
    private void chargerAnglais(Matiere matiere, ContenuService contenus) {
        contenus.ajouter(new Cours(
            "Vocabulaire : la ville, les transports et l'environnement",
            """
                1. Les espaces de la ville
                Du centre vers la périphérie : le downtown ou city centre (cœur des affaires et des commerces), les quartiers résidentiels, la suburb (la banlieue) et les outskirts (la lointaine périphérie, souvent à la limite de la campagne). À cela s'ajoutent le neighbourhood (le quartier), le district et l'inner city.
                Attention : une suburb anglophone évoque le plus souvent des maisons individuelles avec jardin, habitées par des familles aisées, ce qui est l'inverse de la connotation française de « banlieue ». Pour une banlieue populaire française, on précisera a working-class suburb.
                L'urban sprawl est l'étalement urbain : la ville s'étend en périphérie, consomme des terres agricoles et allonge les distances. Son effet direct est le commute (le trajet domicile-travail quotidien), et avec lui le traffic jam (embouteillage) et le rush hour (heure de pointe). Le mot commuter désigne celui qui fait ce trajet.

                2. Se déplacer
                Les transports urbains : public transport (indénombrable et sans s), the underground / the tube / the subway, a tram, a bus lane (couloir de bus), a cycle path, car-sharing, a commute, to commute.
                Les problèmes : congestion, traffic jam, rush hour, parking, noise.
                Piège : public transport est indénombrable en anglais britannique : jamais de -s. En revanche, traffic jam se compte : two traffic jams est correct.

                3. L'environnement urbain
                Le carbon footprint (l'empreinte carbone) est la quantité de gaz à effet de serre qu'une activité, une personne ou une ville émet. On dit to reduce one's carbon footprint. Il est dénombrable : a large / small carbon footprint, our carbon footprints.
                Les problèmes : la pollution (de l'air, sonore, lumineuse), greenhouse gases, the greenhouse effect, global warming, climate change, waste, landfill (décharge), smog.
                Les réponses : renewable energy (solaire, éolien), to recycle, green spaces, pedestrian zones, to insulate (isoler), energy efficiency.

                4. Décrire une ville et ses enjeux
                - Situer les espaces du plus central au plus lointain : downtown, neighbourhood, suburb, outskirts.
                - Relier la forme de la ville à la mobilité : un étalement important produit des commutes longs et des traffic jams.
                - Nommer les rejets avec le mot exact : carbon footprint, greenhouse gases, pollution (et non « bad air »).
                - Proposer des réponses concrètes : public transport, cycle paths, renewable energy, pedestrian zones.
                - Employer should pour les propositions, et vérifier les indénombrables : public transport, waste, pollution.""",
            NIVEAU, matiere));

        contenus.ajouter(new FicheRevision(
            "Vocabulaire : la ville, les transports et l'environnement",
            """
                Du centre vers l'extérieur : downtown, neighbourhood, suburb, outskirts.
                Suburb n'est pas « banlieue » : en anglais, maisons avec jardin, familles aisées.
                Urban sprawl, puis commutes plus longs, puis traffic jams, puis rejets.
                Public transport est indénombrable : jamais de -s. Traffic jam se compte : two traffic jams.
                Rush hour, congestion, bus lane, cycle path, car-sharing.
                Carbon footprint : empreinte carbone. To reduce one's carbon footprint.
                Greenhouse gases, greenhouse effect, global warming, climate change.
                Réponses : renewable energy, to recycle, pedestrian zones, to insulate.
                Indénombrables à surveiller : public transport, waste, pollution, energy.""",
            NIVEAU, matiere, "downtown, suburb, outskirts, urban sprawl, commute, traffic jam, carbon footprint, public transport"));

        contenus.ajouter(new Cours(
            "La voix passive (passive voice)",
            """
                1. Le passif à tous les temps
                La règle est invariable : be conjugué + past participle. Seul be change de temps, jamais le participe.
                - Présent : is written.
                - Prétérit : was written.
                - Present perfect : has been written.
                - Futur : will be written.
                - Modal : must be written.
                - Présent continu : is being written.
                Piège : mettre le temps sur le participe (The book will written, has wrote). Le past participle ne porte ni temps ni nombre : il reste identique dans les six formes. Tout se joue sur be. L'oubli de be après will ou must est l'erreur la plus fréquente : will written ne contient plus aucun passif. Après un modal, toujours be : will be written, must be written.

                2. Transformer dans les deux sens
                Actif vers passif : le complément d'objet devient sujet, le verbe devient be + participe au même temps, l'ancien sujet devient l'agent derrière by.
                Passif vers actif : l'opération inverse, à condition qu'un agent soit exprimé. Sans agent, on introduit un sujet indéfini comme someone ou people.
                Certains verbes ont deux compléments : give, send, offer, tell, show. Ils admettent donc deux passifs. They gave me a prize. devient I was given a prize. ou A prize was given to me. L'anglais préfère très largement le premier : il met la personne en position de sujet.
                Le ton impersonnel du passif est recherché dans trois genres : le compte rendu scientifique (The solution was heated), la presse (Three people were injured) et les règlements (Phones must be switched off).

                3. Quand ne pas l'employer
                Le passif déplace l'attention. Si l'auteur de l'action est le cœur de l'information, le passif l'enterre ou le supprime. Marie Curie discovered radium met la chercheuse en avant ; Radium was discovered l'efface. Un passif systématique alourdit un texte. Il faut se demander : qui ou quoi est le sujet de mon propos ? C'est lui qui doit être sujet de la phrase.

                4. Passer de l'actif au passif à n'importe quel temps
                1. Repérer le complément d'objet : sans lui, aucun passif n'est possible.
                2. Identifier le temps du verbe actif, y compris s'il comporte un auxiliaire ou un modal.
                3. Écrire be à ce temps exact : is, was, has been, will be, must be, is being.
                4. Ajouter le past participle, invariable, puis décider du sort de l'agent.
                5. Relire : accord de be avec le nouveau sujet, et présence de be après tout modal.""",
            NIVEAU, matiere));

        contenus.ajouter(new FicheRevision(
            "La voix passive (passive voice)",
            """
                Passive = be conjugué + past participle, à tous les temps.
                Présent is written, prétérit was written, perfect has been written.
                Futur will be written, modal must be written, continu is being written.
                Le past participle est invariable : ni temps ni nombre.
                Erreur la plus fréquente : oublier be après un modal.
                Actif vers passif : complément devient sujet, sujet devient agent derrière by.
                Verbes à deux compléments : deux passifs. They gave me a prize devient I was given a prize.
                Ton impersonnel : compte rendu scientifique, presse, règlements.
                Le passif déplace l'attention : ne pas l'employer si l'agent est le cœur du propos.""",
            NIVEAU, matiere, "passive voice, be, past participle, by, agent, modal, present perfect"));
    }
}
