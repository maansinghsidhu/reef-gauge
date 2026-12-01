package io.appfactory.reefgauge.domain.engine

import io.appfactory.reefgauge.domain.model.CareLevel
import io.appfactory.reefgauge.domain.model.SpeciesProfile
import io.appfactory.reefgauge.domain.model.Temperament
import io.appfactory.reefgauge.domain.model.WaterType

@Suppress("LargeClass")
object SpeciesCatalog {

    @Suppress("LongParameterList")
    private fun sp(
        id: String,
        commonName: String,
        scientificName: String,
        waterType: WaterType,
        category: String,
        tempMinC: Double,
        tempMaxC: Double,
        phMin: Double,
        phMax: Double,
        ghMin: Double,
        ghMax: Double,
        minTankLiters: Int,
        temperament: Temperament,
        reefSafe: Boolean,
        schoolingMin: Int,
        careLevel: CareLevel,
        diet: String,
        notes: String,
    ): SpeciesProfile = SpeciesProfile(
        id = id,
        commonName = commonName,
        scientificName = scientificName,
        waterType = waterType,
        category = category,
        tempMinC = tempMinC,
        tempMaxC = tempMaxC,
        phMin = phMin,
        phMax = phMax,
        ghMin = ghMin,
        ghMax = ghMax,
        minTankLiters = minTankLiters,
        temperament = temperament,
        reefSafe = reefSafe,
        schoolingMin = schoolingMin,
        careLevel = careLevel,
        diet = diet,
        notes = notes,
    )

    private val freshwaterCommunity: List<SpeciesProfile> = listOf(
        sp(
            "neon_tetra", "Neon Tetra", "Paracheirodon innesi", WaterType.FRESHWATER,
            "Tetra", 20.0, 26.0, 6.0, 7.0, 2.0, 10.0, 40,
            Temperament.PEACEFUL, true, 6, CareLevel.BEGINNER,
            "Omnivore (flakes, micro pellets, frozen daphnia)",
            "Iconic schooling fish with vibrant blue and red stripes. Keep in groups of 6+."
        ),
        sp(
            "cardinal_tetra", "Cardinal Tetra", "Paracheirodon axelrodi", WaterType.FRESHWATER,
            "Tetra", 23.0, 28.0, 4.5, 6.8, 1.0, 6.0, 60,
            Temperament.PEACEFUL, true, 6, CareLevel.INTERMEDIATE,
            "Omnivore (micro pellets, brine shrimp, frozen foods)",
            "Similar to neon tetra but with full-length red stripe. Prefers soft, acidic water."
        ),
        sp(
            "rummy_nose_tetra", "Rummy-Nose Tetra", "Hemigrammus bleheri", WaterType.FRESHWATER,
            "Tetra", 24.0, 28.0, 5.5, 7.0, 2.0, 8.0, 75,
            Temperament.PEACEFUL, true, 6, CareLevel.INTERMEDIATE,
            "Omnivore (high-quality flakes, bloodworms, micro pellets)",
            "Brilliant red nose serves as a natural indicator of water quality."
        ),
        sp(
            "ember_tetra", "Ember Tetra", "Hyphessobrycon amandae", WaterType.FRESHWATER,
            "Tetra", 24.0, 28.0, 6.0, 7.0, 3.0, 10.0, 30,
            Temperament.PEACEFUL, true, 6, CareLevel.BEGINNER,
            "Omnivore (crushed flakes, baby brine shrimp, micro foods)",
            "Tiny, fiery orange tetra ideal for nano planted aquariums."
        ),
        sp(
            "black_neon_tetra", "Black Neon Tetra", "Hyphessobrycon herbertaxelrodi", WaterType.FRESHWATER,
            "Tetra", 22.0, 26.0, 6.0, 7.5, 4.0, 12.0, 50,
            Temperament.PEACEFUL, true, 6, CareLevel.BEGINNER,
            "Omnivore (flakes, micro pellets, frozen daphnia)",
            "Hardy schooling fish featuring a striking silver and neon white-black stripe."
        ),
        sp(
            "harlequin_rasbora", "Harlequin Rasbora", "Trigonostigma heteromorpha", WaterType.FRESHWATER,
            "Rasbora", 22.0, 26.0, 6.0, 7.5, 2.0, 10.0, 45,
            Temperament.PEACEFUL, true, 6, CareLevel.BEGINNER,
            "Omnivore (quality flakes, micro pellets, frozen cyclops)",
            "Peaceful schooling fish with a distinctive black triangular marking."
        ),
        sp(
            "chilli_rasbora", "Chili Rasbora", "Boraras brigittae", WaterType.FRESHWATER,
            "Rasbora", 24.0, 28.0, 4.0, 6.5, 1.0, 6.0, 20,
            Temperament.PEACEFUL, true, 8, CareLevel.INTERMEDIATE,
            "Micro predator (infusoria, micro worms, crushed flake)",
            "Minature red rasbora, exceptionally peaceful, best kept in heavily planted nano tanks."
        ),
        sp(
            "galaxy_rasbora", "Celestical Pearl Danio", "Danio margaritatus", WaterType.FRESHWATER,
            "Danio", 20.0, 24.0, 6.5, 7.8, 5.0, 15.0, 40,
            Temperament.PEACEFUL, true, 6, CareLevel.BEGINNER,
            "Omnivore (micro pellets, crushed flakes, frozen baby brine)",
            "Stunning pearl-spotted body with bright red fins. Formerly known as Galaxy Rasbora."
        ),
        sp(
            "zebra_danio", "Zebra Danio", "Danio rerio", WaterType.FRESHWATER,
            "Danio", 18.0, 24.0, 6.5, 8.0, 5.0, 19.0, 50,
            Temperament.PEACEFUL, true, 6, CareLevel.BEGINNER,
            "Omnivore (flakes, granules, frozen bloodworms)",
            "Extremely hardy, active swimmer with horizontal blue-gold stripes. Great for beginners."
        ),
        sp(
            "bronze_cory", "Bronze Corydoras", "Corydoras aeneus", WaterType.FRESHWATER,
            "Corydoras Catfish", 21.0, 27.0, 6.0, 8.0, 5.0, 19.0, 75,
            Temperament.PEACEFUL, true, 6, CareLevel.BEGINNER,
            "Omnivore (sinking sinking pellets, shrimp wafers, frozen bloodworms)",
            "Peaceful bottom-dweller. Keep on fine sand or smooth gravel to protect barbels."
        ),
        sp(
            "panda_cory", "Panda Corydoras", "Corydoras panda", WaterType.FRESHWATER,
            "Corydoras Catfish", 20.0, 25.0, 6.0, 7.4, 2.0, 10.0, 60,
            Temperament.PEACEFUL, true, 6, CareLevel.INTERMEDIATE,
            "Omnivore (sinking micro pellets, baby brine shrimp, daphnia)",
            "Charming white-and-black panda patterned bottom dweller. Prefers cooler, pristine water."
        ),
        sp(
            "pygmy_cory", "Pygmy Corydoras", "Corydoras pygmaeus", WaterType.FRESHWATER,
            "Corydoras Catfish", 22.0, 26.0, 6.0, 7.4, 2.0, 8.0, 40,
            Temperament.PEACEFUL, true, 6, CareLevel.BEGINNER,
            "Omnivore (micro sinking pellets, crushed flakes, baby brine)",
            "Tiny schooling cory that frequently mid-water swims in planted setups."
        ),
        sp(
            "siamese_fighting_fish", "Betta / Siamese Fighting Fish", "Betta splendens", WaterType.FRESHWATER,
            "Anabantoid", 24.0, 28.0, 6.0, 7.5, 3.0, 12.0, 20,
            Temperament.SEMI_AGGRESSIVE, true, 1, CareLevel.BEGINNER,
            "Carnivore (betta pellets, frozen bloodworms, brine shrimp)",
            "Solitary labyrinth fish. Males are highly territorial toward other males."
        ),
        sp(
            "honey_gourami", "Honey Gourami", "Trichogaster chuna", WaterType.FRESHWATER,
            "Anabantoid", 22.0, 28.0, 6.0, 7.5, 4.0, 15.0, 45,
            Temperament.PEACEFUL, true, 1, CareLevel.BEGINNER,
            "Omnivore (flakes, freeze-dried daphnia, micro pellets)",
            "Peaceful, warm-colored labyrinth fish suitable for community planted tanks."
        ),
        sp(
            "pearl_gourami", "Pearl Gourami", "Trichopodus leerii", WaterType.FRESHWATER,
            "Anabantoid", 24.0, 28.0, 6.0, 8.0, 5.0, 20.0, 110,
            Temperament.PEACEFUL, true, 1, CareLevel.BEGINNER,
            "Omnivore (flakes, pellets, frozen and live foods)",
            "Elegant lace pattern with glowing orange throat in males. Very peaceful."
        ),
        sp(
            "kuhli_loach", "Kuhli Loach", "Pangio kuhlii", WaterType.FRESHWATER,
            "Loach", 24.0, 30.0, 5.5, 7.0, 1.0, 5.0, 75,
            Temperament.PEACEFUL, true, 3, CareLevel.BEGINNER,
            "Omnivore (sinking pellets, sinking wafers, frozen bloodworms)",
            "Eel-like burrowing scavenger. Nocturnal and social; keep in groups of 3+ on soft sand."
        ),
        sp(
            "clown_loach", "Clown Loach", "Chromobotia macracanthus", WaterType.FRESHWATER,
            "Loach", 25.0, 30.0, 6.0, 7.5, 5.0, 12.0, 300,
            Temperament.PEACEFUL, true, 5, CareLevel.INTERMEDIATE,
            "Omnivore (sinking pellets, snails, vegetables, bloodworms)",
            "Striking orange and black bands. Grows quite large (30cm) and requires massive tanks."
        ),
        sp(
            "yoyo_loach", "Yo-Yo Loach", "Botia almorhae", WaterType.FRESHWATER,
            "Loach", 24.0, 30.0, 6.5, 7.5, 6.0, 15.0, 150,
            Temperament.SEMI_AGGRESSIVE, true, 3, CareLevel.INTERMEDIATE,
            "Omnivore (sinking pellets, snails, frozen bloodworms)",
            "Active patterned loach known for spelling out Y-O-Y-O markings on sides."
        ),
        sp(
            "clown_killifish", "Clown Killifish", "Epiplatys annulatus", WaterType.FRESHWATER,
            "Killifish", 20.0, 25.0, 6.0, 7.0, 2.0, 8.0, 35,
            Temperament.PEACEFUL, true, 1, CareLevel.INTERMEDIATE,
            "Carnivore (micro pellets, baby brine shrimp, fruit flies)",
            "Small surface-dwelling killifish with striking ringed tail fin."
        ),
        sp(
            "australian_rainbow", "Boeseman's Rainbowfish", "Melanotaenia boesemani", WaterType.FRESHWATER,
            "Rainbowfish", 24.0, 28.0, 7.0, 8.0, 8.0, 20.0, 120,
            Temperament.PEACEFUL, true, 6, CareLevel.INTERMEDIATE,
            "Omnivore (flakes, pellets, frozen mysis and brine shrimp)",
            "Bi-colored vibrant blue and orange schooling fish. Very active open swimmers."
        ),
        sp(
            "turquoise_rainbow", "Turquoise Rainbowfish", "Melanotaenia lacustris", WaterType.FRESHWATER,
            "Rainbowfish", 22.0, 26.0, 7.2, 8.2, 10.0, 25.0, 120,
            Temperament.PEACEFUL, true, 6, CareLevel.INTERMEDIATE,
            "Omnivore (high quality flakes, granules, frozen foods)",
            "Stunning metallic turquoise sheen. Peaceful schooling fish from Lake Kutubu."
        ),
        sp(
            "discus", "Discus", "Symphysodon aequifasciatus", WaterType.FRESHWATER,
            "Cichlid", 28.0, 30.0, 6.0, 7.0, 1.0, 6.0, 200,
            Temperament.PEACEFUL, true, 5, CareLevel.ADVANCED,
            "Carnivore / Omnivore (beef heart mixes, high grade pellets, bloodworms)",
            "King of the aquarium. Requires warm, exceptionally clean water and stable parameters."
        ),
        sp(
            "angelfish", "Freshwater Angelfish", "Pterophyllum scalare", WaterType.FRESHWATER,
            "Cichlid", 24.0, 28.0, 6.5, 7.5, 3.0, 10.0, 150,
            Temperament.SEMI_AGGRESSIVE, true, 1, CareLevel.INTERMEDIATE,
            "Omnivore (flakes, cichlid pellets, frozen bloodworms, brine shrimp)",
            "Graceful tall-bodied cichlid. Will eat small neon tetras when fully grown."
        ),
        sp(
            "bristlenose_pleco", "Bristlenose Pleco", "Ancistrus cirrhosus", WaterType.FRESHWATER,
            "Catfish", 22.0, 27.0, 6.5, 7.8, 4.0, 18.0, 110,
            Temperament.PEACEFUL, true, 1, CareLevel.BEGINNER,
            "Herbivore / Omnivore (algae wafers, zucchini, sinking pellets, driftwood)",
            "Hardy algae eater that stays manageable (12-15cm). Males develop bushy tentacles."
        ),
        sp(
            "common_pleco", "Common Plecostomus", "Hypostomus plecostomus", WaterType.FRESHWATER,
            "Catfish", 20.0, 28.0, 7.0, 8.0, 5.0, 20.0, 400,
            Temperament.PEACEFUL, true, 1, CareLevel.INTERMEDIATE,
            "Herbivore / Omnivore (algae wafers, veggies, sinking pellets)",
            "Grows massive (up to 50cm+). Only suitable for huge community setups."
        ),
        sp(
            "clown_pleco", "Clown Pleco", "Panaqolus maccus", WaterType.FRESHWATER,
            "Catfish", 23.0, 28.0, 6.5, 7.5, 4.0, 15.0, 75,
            Temperament.PEACEFUL, true, 1, CareLevel.BEGINNER,
            "Herbivore (wood-grater, zucchini, algae wafers)",
            "Small dwarf pleco (10cm) with yellow/brown banding. Relies on driftwood for digestion."
        ),
        sp(
            "otocinclus", "Otocinclus Catfish", "Otocinclus affinis", WaterType.FRESHWATER,
            "Catfish", 22.0, 26.0, 6.0, 7.5, 2.0, 10.0, 40,
            Temperament.PEACEFUL, true, 3, CareLevel.INTERMEDIATE,
            "Herbivore (soft algae, blanched zucchini, algae wafers)",
            "Premier nano algae-eating catfish. Sensitive to sudden water parameter shifts."
        ),
        sp(
            "cherry_barb", "Cherry Barb", "Puntius titteya", WaterType.FRESHWATER,
            "Barb", 23.0, 27.0, 6.0, 7.5, 4.0, 15.0, 70,
            Temperament.PEACEFUL, true, 6, CareLevel.BEGINNER,
            "Omnivore (flakes, micro pellets, frozen daphnia)",
            "Peaceful barb; males turn deep cherry red when mature. Excellent for community tanks."
        ),
        sp(
            "tiger_barb", "Tiger Barb", "Puntigrus tetrazona", WaterType.FRESHWATER,
            "Barb", 22.0, 26.0, 6.0, 7.5, 5.0, 15.0, 110,
            Temperament.SEMI_AGGRESSIVE, true, 6, CareLevel.BEGINNER,
            "Omnivore (flakes, granules, bloodworms)",
            "Active, nippy barb known for fin-nipping slow-moving tank mates. Keep in large schools of 8+."
        ),
        sp(
            "odessa_barb", "Odessa Barb", "Pethia padamya", WaterType.FRESHWATER,
            "Barb", 20.0, 25.0, 6.5, 7.8, 6.0, 18.0, 110,
            Temperament.PEACEFUL, true, 6, CareLevel.BEGINNER,
            "Omnivore (flakes, pellets, frozen foods)",
            "Striking neon red stripe running down the flank of males. Very active."
        ),
        sp(
            "guppy", "Guppy", "Poecilia reticulata", WaterType.FRESHWATER,
            "Livebearer", 22.0, 28.0, 7.0, 8.5, 10.0, 25.0, 40,
            Temperament.PEACEFUL, true, 3, CareLevel.BEGINNER,
            "Omnivore (flakes, baby brine shrimp, vegetable matter)",
            "Prolific livebearer with endless color morphs. Thrives in hard, alkaline water."
        ),
        sp(
            "molly", "Common Molly", "Poecilia sphenops", WaterType.FRESHWATER,
            "Livebearer", 24.0, 28.0, 7.5, 8.5, 15.0, 30.0, 110,
            Temperament.PEACEFUL, true, 3, CareLevel.BEGINNER,
            "Omnivore / Herbivore (spirulina flakes, blanched veggies)",
            "Adaptable livebearer that appreciates hard water and added marine salt."
        ),
        sp(
            "platy", "Southern Platyfish", "Xiphophorus maculatus", WaterType.FRESHWATER,
            "Livebearer", 20.0, 26.0, 7.0, 8.2, 10.0, 25.0, 75,
            Temperament.PEACEFUL, true, 3, CareLevel.BEGINNER,
            "Omnivore (flakes, algae wafers, frozen brine shrimp)",
            "Hardy, colorful livebearer available in red, yellow, sunset, and Mickey Mouse variants."
        ),
        sp(
            "swordtail", "Green Swordtail", "Xiphophorus hellerii", WaterType.FRESHWATER,
            "Livebearer", 22.0, 26.0, 7.0, 8.2, 10.0, 25.0, 110,
            Temperament.PEACEFUL, true, 3, CareLevel.BEGINNER,
            "Omnivore (flakes, spirulina, freeze-dried daphnia)",
            "Active livebearer where males possess an elongated sword-like caudal fin extension."
        ),
        sp(
            "apistogramma_cacatuoides", "Cockatoo Cichlid", "Apistogramma cacatuoides", WaterType.FRESHWATER,
            "Dwarf Cichlid", 23.0, 28.0, 6.0, 7.2, 3.0, 10.0, 75,
            Temperament.SEMI_AGGRESSIVE, true, 1, CareLevel.INTERMEDIATE,
            "Carnivore (frozen bloodworms, brine shrimp, high protein pellets)",
            "Stunning dwarf cichlid with flamboyant dorsal extensions in males. Cave spawner."
        ),
        sp(
            "bolivian_ram", "Bolivian Ram", "Mikrogeophagus altispinosus", WaterType.FRESHWATER,
            "Dwarf Cichlid", 22.0, 26.0, 6.0, 7.5, 4.0, 12.0, 110,
            Temperament.PEACEFUL, true, 1, CareLevel.BEGINNER,
            "Omnivore (quality flakes, pellets, frozen daphnia and bloodworms)",
            "Hardier relative of the German Blue Ram. Peaceful dwarf cichlid with subtle gold/red hues."
        ),
        sp(
            "german_blue_ram", "German Blue Ram", "Mikrogeophagus ramirezi", WaterType.FRESHWATER,
            "Dwarf Cichlid", 26.0, 30.0, 5.5, 6.8, 2.0, 8.0, 75,
            Temperament.PEACEFUL, true, 1, CareLevel.ADVANCED,
            "Carnivore / Omnivore (micro pellets, frozen brine shrimp, bloodworms)",
            "Breathtaking iridescent blue coloration. Requires pristine, warm, soft water."
        ),
        sp(
            "kohl_tetra", "X-Ray Tetra", "Pristella maxillaris", WaterType.FRESHWATER,
            "Tetra", 22.0, 28.0, 6.0, 8.0, 5.0, 18.0, 60,
            Temperament.PEACEFUL, true, 6, CareLevel.BEGINNER,
            "Omnivore (flakes, micro pellets, daphnia)",
            "Transparent body revealing backbone structure. Extremely hardy community fish."
        ),
        sp(
            "congo_tetra", "Congo Tetra", "Phenacogrammus interruptus", WaterType.FRESHWATER,
            "Tetra", 23.0, 28.0, 6.0, 7.5, 3.0, 12.0, 150,
            Temperament.PEACEFUL, true, 6, CareLevel.INTERMEDIATE,
            "Omnivore (flakes, granules, frozen bloodworms)",
            "Large, iridescent golden-blue tetra with flowing fin extensions in males."
        ),
        sp(
            "black_phantom_tetra", "Black Phantom Tetra", "Hyphessobrycon megalopterus", WaterType.FRESHWATER,
            "Tetra", 20.0, 26.0, 6.0, 7.0, 4.0, 12.0, 60,
            Temperament.PEACEFUL, true, 6, CareLevel.BEGINNER,
            "Omnivore (flakes, micro pellets, frozen foods)",
            "Striking charcoal-grey body with dark vertical shoulder patches."
        ),
    )

    private fun shrimpAndInverts(): List<SpeciesProfile> = listOf(
        sp(
            "cherry_shrimp", "Red Cherry Shrimp", "Neocaridina davidi", WaterType.FRESHWATER,
            "Invertebrate", 18.0, 28.0, 6.5, 8.0, 6.0, 15.0, 20,
            Temperament.PEACEFUL, true, 1, CareLevel.BEGINNER,
            "Omnivore / Herbivore (algae wafers, blanched spinach, bacterAE)",
            "Hardy freshwater dwarf shrimp. Prolific breeder in planted nano tanks."
        ),
        sp(
            "crystal_red_shrimp", "Crystal Red Shrimp", "Caridina cantonensis", WaterType.FRESHWATER,
            "Invertebrate", 20.0, 24.0, 5.8, 6.8, 3.0, 6.0, 20,
            Temperament.PEACEFUL, true, 1, CareLevel.INTERMEDIATE,
            "Omnivore / Herbivore (shrimp pellets, mineral powder, biofilm)",
            "Banded white and red caridina shrimp requiring specialized remineralized RO water."
        ),
        sp(
            "amano_shrimp", "Amano Shrimp", "Caridina multidentata", WaterType.FRESHWATER,
            "Invertebrate", 18.0, 27.0, 6.5, 7.8, 4.0, 15.0, 40,
            Temperament.PEACEFUL, true, 1, CareLevel.BEGINNER,
            "Herbivore / Omnivore (hair algae, biofilm, sinking pellets)",
            "Master algae cleaner for planted setups. Larvae require brackish water to mature."
        ),
        sp(
            "bamboo_shrimp", "Bamboo Shrimp / Fan Shrimp", "Atyopsis moluccensis", WaterType.FRESHWATER,
            "Invertebrate", 22.0, 28.0, 6.5, 7.8, 6.0, 15.0, 110,
            Temperament.PEACEFUL, true, 1, CareLevel.INTERMEDIATE,
            "Filter feeder (suspended micro-foods, powdered spirulina, infusoria)",
            "Filter-feeding shrimp that uses fan-like hands to catch particles in current."
        ),
        sp(
            "nerite_snail", "Zebra Nerite Snail", "Neritina natalensis", WaterType.FRESHWATER,
            "Invertebrate", 21.0, 27.0, 7.0, 8.5, 6.0, 20.0, 20,
            Temperament.PEACEFUL, true, 1, CareLevel.BEGINNER,
            "Herbivore (surface algae, algae wafers, blanched veggies)",
            "Premier glass algae cleaner. Eggs will not hatch in freshwater."
        ),
        sp(
            "mystery_snail", "Mystery Snail", "Pomacea bridgesii", WaterType.FRESHWATER,
            "Invertebrate", 18.0, 28.0, 7.0, 8.2, 8.0, 20.0, 40,
            Temperament.PEACEFUL, true, 1, CareLevel.BEGINNER,
            "Omnivore (blanched zucchini, sinking pellets, algae wafers)",
            "Active freshwater snail with siphon tube and colorful shell morphs."
        ),
        sp(
            "assassin_snail", "Assassin Snail", "Clea helena", WaterType.FRESHWATER,
            "Invertebrate", 20.0, 26.0, 7.0, 8.0, 5.0, 18.0, 20,
            Temperament.PEACEFUL, true, 1, CareLevel.BEGINNER,
            "Carnivore (pest snails, protein pellets, frozen bloodworms)",
            "Snail-eating snail used for natural pest snail population control."
        ),
        sp(
            "rabbit_snail", "Sulawesi Rabbit Snail", "Tylomelania patriarchalis", WaterType.FRESHWATER,
            "Invertebrate", 26.0, 30.0, 7.5, 8.5, 8.0, 20.0, 75,
            Temperament.PEACEFUL, true, 1, CareLevel.INTERMEDIATE,
            "Omnivore / Herbivore (vegetables, sinking pellets, algae)",
            "Large, elephant-trunk-like face with long conical shell. Requires warm, hard water."
        ),
        sp(
            "vampire_shrimp", "Vampire Shrimp", "Atya gabonensis", WaterType.FRESHWATER,
            "Invertebrate", 24.0, 28.0, 7.0, 8.0, 6.0, 18.0, 150,
            Temperament.PEACEFUL, true, 1, CareLevel.INTERMEDIATE,
            "Filter feeder (finely powdered foods, suspended nutrients)",
            "Large, robust blue/purple filter-feeding shrimp with fan appendages."
        ),
        sp(
            "blue_bolt_shrimp", "Blue Bolt Caridina", "Caridina cantonensis var", WaterType.FRESHWATER,
            "Invertebrate", 20.0, 24.0, 6.0, 6.8, 2.0, 5.0, 20,
            Temperament.PEACEFUL, true, 1, CareLevel.ADVANCED,
            "Omnivore / Herbivore (shrimp granules, mineral supplements)",
            "Stunning translucent blue caridina shrimp for dedicated crystal tanks."
        ),
    )

    private fun cichlidAndBrackish(): List<SpeciesProfile> = listOf(
        sp(
            "yellow_lab_cichlid", "Yellow Lab / Electric Yellow", "Labidochromis caeruleus", WaterType.FRESHWATER,
            "African Cichlid", 24.0, 28.0, 7.8, 8.6, 10.0, 20.0, 200,
            Temperament.SEMI_AGGRESSIVE, false, 1, CareLevel.BEGINNER,
            "Omnivore (cichlid pellets, spirulina, protein flakes)",
            "Popular, peaceful Mbuna with bright yellow coloration and black dorsal edging."
        ),
        sp(
            "pseudotropheus_zebra", "Red Zebra Mbuna", "Maylandia estherae", WaterType.FRESHWATER,
            "African Cichlid", 24.0, 28.0, 7.8, 8.6, 12.0, 22.0, 200,
            Temperament.AGGRESSIVE, false, 1, CareLevel.INTERMEDIATE,
            "Herbivore / Omnivore (spirulina flakes, vegetable matter)",
            "Active and territorial Lake Malawi Mbuna. Keep with rocky aquascapes and high stock density."
        ),
        sp(
            "electric_blue_acara", "Electric Blue Acara", "Andinoacara pulcher", WaterType.FRESHWATER,
            "South American Cichlid", 22.0, 28.0, 6.5, 8.0, 5.0, 15.0, 150,
            Temperament.PEACEFUL, true, 1, CareLevel.BEGINNER,
            "Carnivore / Omnivore (pellets, frozen bloodworms, mysis shrimp)",
            "Unusually peaceful New World cichlid with shimmering neon blue sheen."
        ),
        sp(
            "oscar", "Oscar Cichlid", "Astronotus ocellatus", WaterType.FRESHWATER,
            "South American Cichlid", 22.0, 27.0, 6.0, 8.0, 5.0, 20.0, 300,
            Temperament.AGGRESSIVE, false, 1, CareLevel.INTERMEDIATE,
            "Carnivore (large cichlid pellets, shrimp, earthworms)",
            "Intelligent, interactive large cichlid that recognizes its keeper. Grows up to 35cm."
        ),
        sp(
            "green_terror", "Green Terror", "Andinoacara rivulatus", WaterType.FRESHWATER,
            "South American Cichlid", 20.0, 24.0, 6.5, 8.0, 5.0, 15.0, 250,
            Temperament.AGGRESSIVE, false, 1, CareLevel.INTERMEDIATE,
            "Carnivore (pellets, frozen fish, shrimp)",
            "Stunning emerald-spotted cichlid with strong territorial tendencies."
        ),
        sp(
            "frontosa", "Frontosa Cichlid", "Cyphotilapia frontosa", WaterType.FRESHWATER,
            "African Cichlid", 24.0, 26.0, 8.0, 9.0, 12.0, 20.0, 350,
            Temperament.SEMI_AGGRESSIVE, false, 5, CareLevel.INTERMEDIATE,
            "Carnivore (shrimp, fish meat, sinking cichlid pellets)",
            "Majestic white-and-black barred Lake Tanganyika cichlid with prominent forehead hump."
        ),
        sp(
            "shell_dweller", "Multifasciatus Shell Dweller", "Neolamprologus multifasciatus", WaterType.FRESHWATER,
            "African Cichlid", 24.0, 26.0, 8.0, 9.0, 12.0, 20.0, 75,
            Temperament.SEMI_AGGRESSIVE, false, 4, CareLevel.INTERMEDIATE,
            "Carnivore / Omnivore (baby brine shrimp, crushed flakes, micro pellets)",
            "World's smallest cichlid. Lives and breeds exclusively inside empty snail shells."
        ),
        sp(
            "figure_eight_puffer", "Figure 8 Puffer", "Dichotomyctere biocellatus", WaterType.BRACKISH,
            "Pufferfish", 24.0, 28.0, 7.5, 8.2, 10.0, 20.0, 110,
            Temperament.AGGRESSIVE, false, 1, CareLevel.INTERMEDIATE,
            "Carnivore (snails, clams, bloodworms, krill)",
            "Intelligent brackish puffer with eye-spot markings. Needs hard shells to wear teeth down."
        ),
        sp(
            "bumblebee_goby", "Bumblebee Goby", "Brachygobius doriae", WaterType.BRACKISH,
            "Goby", 24.0, 28.0, 7.2, 8.2, 10.0, 20.0, 40,
            Temperament.SEMI_AGGRESSIVE, false, 3, CareLevel.INTERMEDIATE,
            "Carnivore (frozen bloodworms, brine shrimp, daphnia)",
            "Tiny black-and-yellow banded goby. Thrives best in light brackish water conditions."
        ),
        sp(
            "american_flagfish", "American Flagfish", "Jordanella floridae", WaterType.FRESHWATER,
            "Killifish", 15.0, 27.0, 6.5, 8.2, 5.0, 20.0, 75,
            Temperament.SEMI_AGGRESSIVE, true, 1, CareLevel.BEGINNER,
            "Herbivore / Omnivore (hair algae, spirulina flakes, brine shrimp)",
            "Native killifish known for aggressive hair-algae consumption and patriotic red/green stripes."
        ),
    )

    private fun marineAndReef(): List<SpeciesProfile> = marineReefPartA() + marineReefPartB() + marineReefPartC()

    private fun marineReefPartA(): List<SpeciesProfile> = listOf(
        sp(
            "ocellaris_clownfish", "Ocellaris Clownfish", "Amphiprion ocellaris", WaterType.MARINE,
            "Damselfish", 24.0, 27.0, 8.0, 8.4, 0.0, 0.0, 110,
            Temperament.SEMI_AGGRESSIVE, true, 1, CareLevel.BEGINNER,
            "Omnivore (marine flakes, pellets, mysis shrimp, artemia)",
            "Iconic orange-and-white reef fish. Readily hosts anemones in captivity."
        ),
        sp(
            "royal_gramma", "Royal Gramma", "Gramma loreto", WaterType.MARINE,
            "Gramma", 22.0, 26.0, 8.1, 8.4, 0.0, 0.0, 110,
            Temperament.PEACEFUL, true, 1, CareLevel.BEGINNER,
            "Carnivore / Omnivore (mysis shrimp, cyclop-eeze, marine pellets)",
            "Vibrant purple front and bright yellow rear. Needs cave overhangs."
        ),
        sp(
            "firefish_goby", "Firefish Goby", "Nemateleotris magnifica", WaterType.MARINE,
            "Goby", 22.0, 26.0, 8.1, 8.4, 0.0, 0.0, 110,
            Temperament.PEACEFUL, true, 1, CareLevel.BEGINNER,
            "Carnivore (mysis, brine shrimp, enriched micro pellets)",
            "Slender white-to-red gradient body with dramatic dorsal flag. Jump risk; needs lid."
        ),
        sp(
            "yellow_watchman_goby", "Yellow Watchman Goby", "Cryptocentrus cinctus", WaterType.MARINE,
            "Goby", 24.0, 27.0, 8.1, 8.4, 0.0, 0.0, 110,
            Temperament.PEACEFUL, true, 1, CareLevel.BEGINNER,
            "Carnivore (mysis shrimp, brine shrimp, meaty foods)",
            "Bright yellow benthic goby that forms a symbiotic burrowing bond with pistol shrimp."
        ),
        sp(
            "pistol_shrimp", "Tiger Pistol Shrimp", "Alpheus bellulus", WaterType.MARINE,
            "Invertebrate", 24.0, 27.0, 8.1, 8.4, 0.0, 0.0, 110,
            Temperament.PEACEFUL, true, 1, CareLevel.BEGINNER,
            "Carnivore (meaty scraps, sinking pellets, frozen mysis)",
            "Forms mutualistic partnership with watchman gobies, creating shared sand burrows."
        ),
        sp(
            "cleaner_shrimp", "Skunk Cleaner Shrimp", "Lysmata amboinensis", WaterType.MARINE,
            "Invertebrate", 23.0, 27.0, 8.1, 8.4, 0.0, 0.0, 110,
            Temperament.PEACEFUL, true, 1, CareLevel.BEGINNER,
            "Omnivore / Cleaner (mysis, meaty scraps, fish parasites)",
            "Sets up cleaning stations to remove parasites from reef fish."
        ),
        sp(
            "mandarin_dragonet", "Mandarin Dragonet", "Synchiropus splendidus", WaterType.MARINE,
            "Dragonet", 24.0, 27.0, 8.1, 8.4, 0.0, 0.0, 200,
            Temperament.PEACEFUL, true, 1, CareLevel.ADVANCED,
            "Carnivore (live copepods, amphipods, enriched artemia)",
            "Exquisite neon blue and orange psychedelic pattern. Requires established pod refugium."
        ),
        sp(
            "yellow_tang", "Yellow Tang", "Zebrasoma flavescens", WaterType.MARINE,
            "Tang", 24.0, 28.0, 8.1, 8.4, 0.0, 0.0, 350,
            Temperament.SEMI_AGGRESSIVE, true, 1, CareLevel.INTERMEDIATE,
            "Herbivore (marine algae sheets, nori, spirulina flakes)",
            "Stunning canary-yellow surgeonfish. Active grazer requiring ample swimming length."
        ),
    )

    private fun marineReefPartB(): List<SpeciesProfile> = listOf(
        sp(
            "blue_hippo_tang", "Blue Hippo Tang", "Paracanthurus hepatus", WaterType.MARINE,
            "Tang", 24.0, 28.0, 8.1, 8.4, 0.0, 0.0, 450,
            Temperament.SEMI_AGGRESSIVE, true, 1, CareLevel.INTERMEDIATE,
            "Herbivore / Omnivore (nori, algae, mysis shrimp)",
            "Famous royal blue tang with black palette marking. Grows large and active."
        ),
        sp(
            "flame_angelfish", "Flame Angelfish", "Centropyge loricula", WaterType.MARINE,
            "Angelfish", 24.0, 26.0, 8.1, 8.4, 0.0, 0.0, 150,
            Temperament.SEMI_AGGRESSIVE, false, 1, CareLevel.INTERMEDIATE,
            "Omnivore / Herbivore (marine algae, sponge matter, mysis)",
            "Brilliant red-orange body with vertical black stripes. May nip stony coral polyps."
        ),
        sp(
            "coral_beauty", "Coral Beauty Angelfish", "Centropyge bispinosa", WaterType.MARINE,
            "Angelfish", 24.0, 26.0, 8.1, 8.4, 0.0, 0.0, 150,
            Temperament.SEMI_AGGRESSIVE, false, 1, CareLevel.BEGINNER,
            "Omnivore / Herbivore (spirulina, algae sheets, frozen mysis)",
            "Deep royal blue and vibrant orange dwarf angelfish. Hardy and adaptable."
        ),
        sp(
            "six_line_wrasse", "Six-Line Wrasse", "Pseudocheilinus hexataenia", WaterType.MARINE,
            "Wrasse", 24.0, 27.0, 8.1, 8.4, 0.0, 0.0, 110,
            Temperament.SEMI_AGGRESSIVE, true, 1, CareLevel.INTERMEDIATE,
            "Carnivore (brine shrimp, mysis, flatworms, copepods)",
            "Active pink-and-blue striped wrasse that controls pest pyramidellid snails."
        ),
        sp(
            "banggai_cardinalfish", "Banggai Cardinalfish", "Pterapogon kauderni", WaterType.MARINE,
            "Cardinalfish", 24.0, 27.0, 8.1, 8.4, 0.0, 0.0, 110,
            Temperament.PEACEFUL, true, 1, CareLevel.BEGINNER,
            "Carnivore (frozen brine shrimp, mysis, cyclops)",
            "Striking black-and-white patterned mouthbrooder with long elegant fin streamers."
        ),
        sp(
            "pajama_cardinalfish", "Pajama Cardinalfish", "Sphaeramia nematoptera", WaterType.MARINE,
            "Cardinalfish", 24.0, 27.0, 8.1, 8.4, 0.0, 0.0, 110,
            Temperament.PEACEFUL, true, 1, CareLevel.BEGINNER,
            "Carnivore (mysis, brine shrimp, prepared marine foods)",
            "Polka-dotted body with yellow face and dark mid-body band. Peaceful shoaler."
        ),
    )

    private fun marineReefPartC(): List<SpeciesProfile> = listOf(
        sp(
            "tailspot_blenny", "Tailspot Blenny", "Ecsenius stigmatura", WaterType.MARINE,
            "Blenny", 24.0, 27.0, 8.1, 8.4, 0.0, 0.0, 75,
            Temperament.PEACEFUL, true, 1, CareLevel.BEGINNER,
            "Herbivore / Omnivore (algae, microalgae, prepared frozen foods)",
            "Charming rock-dwelling blenny with expressive eyes and dark caudal spot."
        ),
        sp(
            "lawnmower_blenny", "Lawnmower Blenny", "Salarias fasciatus", WaterType.MARINE,
            "Blenny", 24.0, 27.0, 8.1, 8.4, 0.0, 0.0, 150,
            Temperament.PEACEFUL, true, 1, CareLevel.BEGINNER,
            "Herbivore (microalgae films, nori, spirulina)",
            "Master hair-algae consumer with frog-like face and camouflage coloration."
        ),
        sp(
            "green_chromis", "Blue/Green Chromis", "Chromis viridis", WaterType.MARINE,
            "Damselfish", 24.0, 27.0, 8.1, 8.4, 0.0, 0.0, 110,
            Temperament.PEACEFUL, true, 5, CareLevel.BEGINNER,
            "Omnivore (flakes, mysis shrimp, brine shrimp)",
            "Peaceful shimmering green shoaling damselfish for mixed reefs."
        ),
        sp(
            "orchid_dottyback", "Orchid Dottyback", "Pseudochromis fridmani", WaterType.MARINE,
            "Dottyback", 24.0, 27.0, 8.1, 8.4, 0.0, 0.0, 110,
            Temperament.SEMI_AGGRESSIVE, true, 1, CareLevel.BEGINNER,
            "Carnivore (mysis shrimp, brine shrimp, marine pellets)",
            "Dazzling magenta purple dottyback. Captive bred specimens are very peaceful."
        ),
        sp(
            "copperband_butterflyfish", "Copperband Butterflyfish", "Chelmon rostratus", WaterType.MARINE,
            "Butterflyfish", 24.0, 27.0, 8.1, 8.4, 0.0, 0.0, 300,
            Temperament.PEACEFUL, false, 1, CareLevel.ADVANCED,
            "Carnivore (mysis, live blackworms, clam on half shell)",
            "Stunning elongated snout used for hunting aptasia and fan worms. Delicate feeder."
        ),
        sp(
            "trochus_snail", "Trochus Snail", "Trochus niloticus", WaterType.MARINE,
            "Invertebrate", 22.0, 26.0, 8.1, 8.4, 0.0, 0.0, 40,
            Temperament.PEACEFUL, true, 1, CareLevel.BEGINNER,
            "Herbivore (glass algae, microalgae, rock biofilms)",
            "Exceptional reef snail that can right itself if flipped over."
        ),
        sp(
            "nassarius_snail", "Nassarius Snail", "Nassarius vibex", WaterType.MARINE,
            "Invertebrate", 22.0, 27.0, 8.1, 8.4, 0.0, 0.0, 40,
            Temperament.PEACEFUL, true, 1, CareLevel.BEGINNER,
            "Carnivore / Scavenger (detritus, leftover meaty food, sinking pellets)",
            "Burrowing sand-sifting scavenger that emerges instantly when food is added."
        ),
        sp(
            "scarlet_hermit_crab", "Scarlet Reef Hermit Crab", "Paguristes cadenati", WaterType.MARINE,
            "Invertebrate", 23.0, 27.0, 8.1, 8.4, 0.0, 0.0, 40,
            Temperament.PEACEFUL, true, 1, CareLevel.BEGINNER,
            "Omnivore / Algae Eater (detritus, algae, hair algae, meaty scraps)",
            "Bright red hermit crab that aggressively consumes nuisance algae and hair algae."
        ),
        sp(
            "tuxedo_urchin", "Namibia Tuxedo Urchin", "Mespilia globulus", WaterType.MARINE,
            "Invertebrate", 22.0, 26.0, 8.1, 8.4, 0.0, 0.0, 110,
            Temperament.PEACEFUL, true, 1, CareLevel.INTERMEDIATE,
            "Herbivore (coralline algae, turf algae, macroalgae)",
            "Compact algae-eating urchin that decorates itself with bits of shell and debris."
        ),
        sp(
            "bubble_tip_anemone", "Bubble Tip Anemone", "Entacmaea quadricolor", WaterType.MARINE,
            "Anemone", 24.0, 27.0, 8.1, 8.4, 0.0, 0.0, 150,
            Temperament.SEMI_AGGRESSIVE, true, 1, CareLevel.ADVANCED,
            "Carnivore / Photosynthetic (mysis, silversides, robust lighting)",
            "Popular host anemone featuring bulbous tentacle tips. Requires mature reef tank."
        ),
    )

    val allSpecies: List<SpeciesProfile> by lazy {
        freshwaterCommunity + shrimpAndInverts() + cichlidAndBrackish() + marineAndReef()
    }

    fun findById(id: String): SpeciesProfile? {
        return allSpecies.find { it.id == id }
    }

    fun search(query: String, waterType: WaterType? = null): List<SpeciesProfile> {
        val trimmed = query.trim().lowercase()
        return allSpecies.filter { profile ->
            val matchesWater = waterType == null || profile.waterType == waterType
            if (!matchesWater) return@filter false

            if (trimmed.isEmpty()) return@filter true

            profile.commonName.lowercase().contains(trimmed) ||
                profile.scientificName.lowercase().contains(trimmed) ||
                profile.category.lowercase().contains(trimmed) ||
                profile.notes.lowercase().contains(trimmed)
        }
    }
}
