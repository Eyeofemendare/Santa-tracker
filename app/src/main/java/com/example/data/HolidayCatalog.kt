package com.example.data

enum class MiniGameId(
    val id: String,
    val title: String,
    val subtitle: String,
    val emoji: String
) {
    CATCH_GIFTS(
        id = "catch_gifts",
        title = "Πιάσε τα Δώρα",
        subtitle = "Οδήγησε το έλκηθρο και μάζεψε δώρα και αστέρια!",
        emoji = "🎁"
    ),
    MEMORY(
        id = "memory",
        title = "Μνήμη Γιορτών",
        subtitle = "Βρες όλα τα χριστουγεννιάτικα ζευγάρια καρτών!",
        emoji = "🃏"
    ),
    TRIVIA(
        id = "trivia",
        title = "Κουίζ Βόρειου Πόλου",
        subtitle = "Δοκίμασε τι ξέρεις για τα Χριστούγεννα και την Πρωτοχρονιά!",
        emoji = "❓"
    ),
    ORNAMENT_TAP(
        id = "ornament_tap",
        title = "Φωτεινά Στολίδια",
        subtitle = "Άγγιξε όσα περισσότερα μαγικά στολίδια προλάβεις σε 30''!",
        emoji = "✨"
    )
}

data class SantaRouteStop(
    val id: Int,
    val city: String,
    val country: String,
    val greeting: String,
    val fact: String,
    val mapX: Float, // 0..1 on equirectangular img_polar_map
    val mapY: Float, // 0..1 on equirectangular img_polar_map
    val giftsDeliveredMillions: Int
)

data class WorkshopStation(
    val id: String,
    val title: String,
    val detail: String,
    val emoji: String,
    val progress: Float,
    val activeElves: Int
)

data class AdventSurprise(
    val day: Int,
    val title: String,
    val message: String,
    val activityTip: String,
    val emoji: String,
    val gameId: MiniGameId
)

data class TriviaQuestion(
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val funFact: String
)

object HolidayCatalog {
    // Coordinates aligned to img_polar_map equirectangular projection
    val santaRouteStops: List<SantaRouteStop> = listOf(
        SantaRouteStop(
            id = 0,
            city = "Ροβανιέμι",
            country = "Βόρειος Πόλος",
            greeting = "Hyvää Joulua!",
            fact = "Εδώ το έλκηθρο γεμίζει με εκατομμύρια λαμπερά δώρα και ο Ρούντολφ ανάβει τη μύτη του!",
            mapX = 0.565f,
            mapY = 0.165f,
            giftsDeliveredMillions = 0
        ),
        SantaRouteStop(
            id = 1,
            city = "Σίδνεϊ",
            country = "Αυστραλία",
            greeting = "Merry Christmas!",
            fact = "Στην Αυστραλία τα Χριστούγεννα είναι καλοκαίρι και ο Άγιος Βασίλης περνάει πάνω από τις παραλίες!",
            mapX = 0.895f,
            mapY = 0.765f,
            giftsDeliveredMillions = 420
        ),
        SantaRouteStop(
            id = 2,
            city = "Τόκιο",
            country = "Ιαπωνία",
            greeting = "Merii Kurisumasu!",
            fact = "Τα παιδιά στο Τόκιο απολαμβάνουν φράουλα-κέικ και φωτεινές γιορτινές βόλτες!",
            mapX = 0.870f,
            mapY = 0.365f,
            giftsDeliveredMillions = 1150
        ),
        SantaRouteStop(
            id = 3,
            city = "Νέο Δελχί",
            country = "Ινδία",
            greeting = "Shubh Christmas!",
            fact = "Τα σπίτια στολίζονται με πολύχρωμα φαναράκια και αστέρια από χαρτί!",
            mapX = 0.715f,
            mapY = 0.435f,
            giftsDeliveredMillions = 2380
        ),
        SantaRouteStop(
            id = 4,
            city = "Κάιρο",
            country = "Αίγυπτος",
            greeting = "Eid Milad Saeed!",
            fact = "Ο Άγιος Βασίλης πέταξε δίπλα στις μεγάλες Πυραμίδες κάτω από έναστρο ουρανό!",
            mapX = 0.585f,
            mapY = 0.415f,
            giftsDeliveredMillions = 3190
        ),
        SantaRouteStop(
            id = 5,
            city = "Αθήνα",
            country = "Ελλάδα",
            greeting = "Καλά Χριστούγεννα!",
            fact = "Εδώ τα παιδιά λένε τα κάλαντα, στολίζουν καραβάκι και περιμένουν μελομακάρονα και κουραμπιέδες!",
            mapX = 0.562f,
            mapY = 0.352f,
            giftsDeliveredMillions = 3840
        ),
        SantaRouteStop(
            id = 6,
            city = "Θεσσαλονίκη",
            country = "Ελλάδα",
            greeting = "Χρόνια Πολλά!",
            fact = "Στάση πάνω από τον Λευκό Πύργο με ζεστά τρίγωνα Πανοράματος για το διάλειμμα των ξωτικών!",
            mapX = 0.556f,
            mapY = 0.326f,
            giftsDeliveredMillions = 3990
        ),
        SantaRouteStop(
            id = 7,
            city = "Παρίσι",
            country = "Γαλλία",
            greeting = "Joyeux Noël!",
            fact = "Ο Πύργος του Άιφελ λάμπει σαν τεράστιο χριστουγεννιάτικο στολίδι για το έλκηθρο!",
            mapX = 0.495f,
            mapY = 0.285f,
            giftsDeliveredMillions = 4680
        ),
        SantaRouteStop(
            id = 8,
            city = "Λονδίνο",
            country = "Ην. Βασίλειο",
            greeting = "Happy Christmas!",
            fact = "Πάνω από το Μπιγκ Μπεν τα παιδιά αφήνουν ένα καρότο για τους ταράνδους!",
            mapX = 0.482f,
            mapY = 0.258f,
            giftsDeliveredMillions = 5240
        ),
        SantaRouteStop(
            id = 9,
            city = "Ρίο ντε Τζανέιρο",
            country = "Βραζιλία",
            greeting = "Feliz Natal!",
            fact = "Μουσική, χαμόγελα και τεράστιο φωτεινό δέντρο πάνω στη λιμνοθάλασσα!",
            mapX = 0.355f,
            mapY = 0.700f,
            giftsDeliveredMillions = 6120
        ),
        SantaRouteStop(
            id = 10,
            city = "Νέα Υόρκη",
            country = "Η.Π.Α.",
            greeting = "Happy Holidays!",
            fact = "Χιόνι στο Σέντραλ Παρκ και λάμψη σε όλη την πόλη καθώς το ταξίδι συνεχίζεται!",
            mapX = 0.265f,
            mapY = 0.335f,
            giftsDeliveredMillions = 7080
        )
    )

    val workshopStations: List<WorkshopStation> = listOf(
        WorkshopStation(
            id = "wrap",
            title = "Συσκευασία Δώρων",
            detail = "Τα ξωτικά τυλίγουν πακέτα με χρυσές κορδέλες και αστεράκια.",
            emoji = "🎁",
            progress = 0.86f,
            activeElves = 142
        ),
        WorkshopStation(
            id = "reindeer",
            title = "Φροντίδα Ταράνδων",
            detail = "Ο Ρούντολφ και η παρέα του τρώνε μαγικά καρότα για πολλή ενέργεια.",
            emoji = "🦌",
            progress = 0.94f,
            activeElves = 28
        ),
        WorkshopStation(
            id = "sleigh",
            title = "Δοκιμή Έλκηθρου",
            detail = "Γυάλισμα των πέδιλων και έλεγχος στα κουδουνάκια για ομαλή πτήση.",
            emoji = "🛷",
            progress = 0.78f,
            activeElves = 45
        ),
        WorkshopStation(
            id = "mail",
            title = "Ταχυδρομείο Ευχών",
            detail = "Διαβάζουμε με αγάπη κάθε γράμμα από τα παιδιά όλου του κόσμου!",
            emoji = "✉️",
            progress = 0.91f,
            activeElves = 84
        )
    )

    private val adventTexts = listOf(
        Triple("Πρώτη Σπίθα", "Άναψε το πρώτο φωτάκι στον Βόρειο Πόλο! Οι τάρανδοι ξύπνησαν χαρούμενοι.", "Πες σε κάποιον «Καλή αρχή στον Δεκέμβρη!»."),
        Triple("Ζεστή Σοκολάτα", "Τα ξωτικά ετοίμασαν κακάο με κανέλα και μικρά marshmallows.", "Ζωγράφισε μια κούπα ζεστή σοκολάτα."),
        Triple("Μαγική Λίστα", "Ο Άγιος Βασίλης έξυσε τη χρυσή του πένα για να διαβάσει τα πρώτα γράμματα.", "Γράψε 3 πράγματα για τα οποία είσαι ευγνώμων."),
        Triple("Χορός των Ξωτικών", "Στο εργαστήριο παίζουν χριστουγεννιάτικες μελωδίες όλη μέρα!", "Βάλε το αγαπημένο σου γιορτινό τραγούδι και χόρεψε."),
        Triple("Χάρτινες Νιφάδες", "Κάθε χιονονιφάδα έχει μοναδικό σχήμα — καμία δεν είναι ίδια με άλλη.", "Φτιάξε μια μικρή ζωγραφιά με 3 διαφορετικές νιφάδες."),
        Triple("Καραβάκι & Δέντρο", "Στην Ελλάδα στολίζουμε και καραβάκι και δέντρο για καλή τύχη!", "Μέτρα πόσα αστέρια ή στολίδια έχει το σπίτι σου."),
        Triple("Μυρωδιά Κανέλας", "Τα πρώτα μελομακάρονα βγήκαν από τον φούρνο του Βόρειου Πόλου!", "Αγκάλιασε ένα αγαπημένο σου πρόσωπο."),
        Triple("Κουδουνάκια", "Τα ασημένια κουδουνάκια του έλκηθρου γυαλίστηκαν και αστράφτουν.", "Κάνε μια ευχή για τους φίλους σου."),
        Triple("Φως στο Παράθυρο", "Το Βόρειο Σέλας ζωγράφισε πράσινες και χρυσές κορδέλες στον ουρανό.", "Κοίταξε τον νυχτερινό ουρανό και βρες το πιο λαμπερό αστέρι."),
        Triple("Καλός Λόγος", "Κάθε καλή πράξη προσθέτει μαγική χρυσόσκονη στο έλκηθρο!", "Κάνε σήμερα ένα όμορφο κομπλιμέντο."),
        Triple("Ρούντολφ Express", "Ο Ρούντολφ έκανε τη δοκιμαστική του πτήση γύρω από τα έλατα.", "Βγάλε μια αστεία φωτογραφία στο Photo Booth!"),
        Triple("Μυστικό Παραμύθι", "Τα ξωτικά διάβασαν ένα παλιό βιβλίο για την πρώτη νύχτα των δώρων.", "Ζήτα από τον Άγιο Βασίλη ένα παραμύθι στα Μηνύματα!"),
        Triple("Κουραμπιέδες", "Η κουζίνα του Βόρειου Πόλου γέμισε άχνη ζάχαρη σαν χιόνι!", "Βοήθησε σήμερα σε μια μικρή δουλειά στο σπίτι."),
        Triple("Αστέρι της Αγάπης", "Ένα φωτεινό αστέρι δείχνει τον δρόμο σε όλα τα καράβια και τα έλκηθρα.", "Χαμογέλασε σε κάποιον που συναντήσεις."),
        Triple("Κορδέλες & Χρώματα", "Κόκκινο, χρυσό και πράσινο: τα πιο χαρούμενα χρώματα του χειμώνα!", "Βρες 3 κόκκινα αντικείμενα γύρω σου."),
        Triple("Γράμμα στον Άγιο", "Το ταχυδρομείο δουλεύει ασταμάτητα — έστειλες το δικό σου γράμμα;", "Άνοιξε την καρτέλα «Γράμμα» και γράψε τις ευχές σου!"),
        Triple("Χιονάνθρωπος", "Ο μικρός Όλαφ των ξωτικών φόρεσε κασκόλ και καπέλο!", "Φαντάσου τι όνομα θα έδινες στον δικό σου χιονάνθρωπο."),
        Triple("Τραγούδι Κάλαντα", "Έχετε ξεκινήσει πρόβα για τα κάλαντα των Χριστουγέννων;", "Τραγούδησε μια στροφή από τα κάλαντα!"),
        Triple("Φυλαχτό Αστεριού", "Ένα χρυσό αστέρι φυλάει τις πιο όμορφες αναμνήσεις της χρονιάς.", "Θυμήσου την πιο χαρούμενη στιγμή σου φέτος."),
        Triple("Νύχτα Φαναριών", "Τα μικρά φαναράκια οδηγούν τους ταράνδους στον διάδρομο απογείωσης.", "Κλείσε τα μάτια για 10 δευτερόλεπτα και κάνε μια ήρεμη ευχή."),
        Triple("Ζωηρή Προετοιμασία", "Σχεδόν όλα τα δώρα είναι έτοιμα — μένουν ελάχιστες μέρες!", "Μοιράσου ένα παιχνίδι ή χαμόγελο με φίλους."),
        Triple("Χάρτης Πτήσης", "Ο Άγιος Βασίλης σχεδίασε τη διαδρομή πάνω από την Ελλάδα!", "Δες τη «Δοκιμαστική Πτήση» στον Χάρτη."),
        Triple("Τελευταίος Έλεγχος", "Αύριο είναι παραμονή! Όλα τα ξωτικά φωνάζουν «Χο χο χο!».", "Ετοίμασε το πιο όμορφο χαμόγελό σου!"),
        Triple("Παραμονή Χριστουγέννων", "Η μεγάλη μαγική νύχτα έφτασε! Το έλκηθρο απογειώνεται!", "Καλά Χριστούγεννα και μια υπέροχη Πρωτοχρονιά!")
    )

    private val adventEmojis = listOf(
        "✨", "☕", "📜", "🎶", "❄️", "⛵", "🍪", "🔔",
        "🌌", "💛", "🦌", "📖", "☃️", "⭐", "🎀", "✉️",
        "🧣", "🎵", "🌟", "🏮", "🎁", "🗺️", "🛷", "🎄"
    )

    val adventSurprises: List<AdventSurprise> = adventTexts.mapIndexed { idx, triple ->
        val game = MiniGameId.entries[idx % MiniGameId.entries.size]
        AdventSurprise(
            day = idx + 1,
            title = triple.first,
            message = triple.second,
            activityTip = triple.third,
            emoji = adventEmojis[idx],
            gameId = game
        )
    }

    val triviaQuestions: List<TriviaQuestion> = listOf(
        TriviaQuestion(
            question = "Ποιος τάρανδος έχει τη λαμπερή κόκκινη μύτη;",
            options = listOf("Ο Ντάσερ", "Ο Ρούντολφ", "Ο Κόμετ", "Ο Μπλίτζεν"),
            correctIndex = 1,
            funFact = "Ο Ρούντολφ καθοδηγεί το έλκηθρο ακόμα και μέσα στην πιο πυκνή ομίχλη!"
        ),
        TriviaQuestion(
            question = "Ποιο παραδοσιακό γλυκό έχει μέλι και καρύδια;",
            options = listOf("Κουραμπιές", "Βασιλόπιτα", "Μελομακάρονο", "Λουκούμι"),
            correctIndex = 2,
            funFact = "Τα μελομακάρονα μοσχοβολούν πορτοκάλι, μέλι και κανέλα σε κάθε ελληνικό σπίτι!"
        ),
        TriviaQuestion(
            question = "Τι κρύβουμε μέσα στη βασιλόπιτα την Πρωτοχρονιά;",
            options = listOf("Ένα αστέρι", "Ένα φλουρί", "Ένα κουδουνάκι", "Ένα γράμμα"),
            correctIndex = 1,
            funFact = "Όποιος βρει το φλουρί λέγεται πως θα έχει καλή τύχη όλη τη χρονιά!"
        ),
        TriviaQuestion(
            question = "Πώς λέγεται το χωριό του Άγιου Βασίλη στη Φινλανδία;",
            options = listOf("Ροβανιέμι", "Όσλο", "Βιέννη", "Ζυρίχη"),
            correctIndex = 0,
            funFact = "Το Ροβανιέμι βρίσκεται ακριβώς πάνω στον Αρκτικό Κύκλο!"
        ),
        TriviaQuestion(
            question = "Τι άλλο στολίζουμε παραδοσιακά στην Ελλάδα εκτός από δέντρο;",
            options = listOf("Ποδήλατο", "Καραβάκι", "Αερόστατο", "Ομπρέλα"),
            correctIndex = 1,
            funFact = "Το χριστουγεννιάτικο καραβάκι τιμά τη ναυτική παράδοση της Ελλάδας!"
        ),
        TriviaQuestion(
            question = "Ποια είναι η πρώτη μέρα του νέου χρόνου;",
            options = listOf("25 Δεκεμβρίου", "31 Δεκεμβρίου", "1 Ιανουαρίου", "6 Ιανουαρίου"),
            correctIndex = 2,
            funFact = "Στην Ελλάδα την 1η Ιανουαρίου γιορτάζουμε τον Άγιο Βασίλη και την Πρωτοχρονιά!"
        ),
        TriviaQuestion(
            question = "Τι φωνάζει χαρούμενα ο Άγιος Βασίλης;",
            options = listOf("Μπαμ μπουμ!", "Χο χο χο!", "Γεια σας!", "Τικ τοκ!"),
            correctIndex = 1,
            funFact = "Το γέλιο του ακούγεται πάνω από τα χιονισμένα βουνά του Βόρειου Πόλου!"
        ),
        TriviaQuestion(
            question = "Πόσα παράθυρα έχει συνήθως ένα ημερολόγιο Advent;",
            options = listOf("12", "20", "24", "31"),
            correctIndex = 2,
            funFact = "Κάθε μέρα από την 1η ως την 24η Δεκεμβρίου κρύβει μια γιορτινή έκπληξη!"
        ),
        TriviaQuestion(
            question = "Ποιοι βοηθούν τον Άγιο Βασίλη να φτιάξει τα δώρα;",
            options = listOf("Πιγκουίνοι", "Ξωτικά", "Δελφίνια", "Δράκοι"),
            correctIndex = 1,
            funFact = "Τα ξωτικά τραγουδούν χαρούμενα καθώς τυλίγουν τα πακέτα με κορδέλες!"
        ),
        TriviaQuestion(
            question = "Τι κρεμάμε δίπλα στο τζάκι για μικρά δώρα;",
            options = listOf("Γάντια", "Κάλτσες", "Καπέλα", "Πετσέτες"),
            correctIndex = 1,
            funFact = "Οι πολύχρωμες κάλτσες γεμίζουν με γλυκά, ζαχαρωτά και μικρές εκπλήξεις!"
        )
    )
}
