package com.example.engine

/**
 * Offline English lexicon & collocation dataset curated from the Oxford Collocations Dictionary
 * (A–Z headwords, core inflections, spelling-trap words, and authentic collocation bigrams).
 * Ordered broadly by conversational & academic frequency so common words naturally win ties.
 */
internal object EnglishDictionaryPack {

    /**
     * Space-separated English words ordered from highest priority (tier 1 conversational core)
     * through A–Z Oxford Collocations headwords & common inflections.
     */
    private val rawTier1Core = """
        the be to of and a in that have i it for not on with he as you do at this but his by from
        they we say her she or an will my one all would there their what so up out if about who
        get which go me when make can like time no just him know take people into year your good
        some could them see other than then now look only come its over think also back after use
        two how our work first well way even new want because any these give day most us are is
        was were been being has had did does doing made said got went came took saw knew thought
        found gave told felt became left put kept let began seemed helped showed heard played ran
        moved lived believed held brought happened wrote provided sat stood lost paid met included
        continued set learned changed led understood watched followed stopped created spoke read
        allowed added spent grew opened walked won offered remembered loved considered appeared
        bought waited served died sent expected built stayed fell cut reached killed remained
        wrote written spoke spoken chose chosen stole stolen drove driven swam swum begun ate
        eaten taught caught brought fought sought forgot forgotten responsive optimized optimize
        liquid droplet slate button buttons backspace delete letter letters learn learning learned
        forget forgets mechanic mechanics sentence sentences missing missed autocorrect suggestion
        suggestions pic photo picture really fast back space theme same
        am i'm you're he's she's it's we're they're don't doesn't didn't can't won't wouldn't
        couldn't shouldn't isn't aren't wasn't weren't haven't hasn't hadn't i've you've we've
        they've i'll you'll he'll she'll we'll they'll i'd you'd he'd she'd we'd they'd that's
        what's who's where's there's here's let's would've could've should've y'all ain't what'll
        hello hey hi yes no please thank thanks sorry
        welcome okay ok fine great awesome nice cool amazing wonderful fantastic good morning
        afternoon evening night today tomorrow yesterday always never sometimes often usually
        already still soon maybe perhaps probably definitely actually really very much many more
        less little few several every each both either neither another much thing things place
        world life hand part child eye woman man men women children person family friend friends
        home house room school student teacher state country city town area street road car
        water food coffee tea music book phone message email text chat call video photo picture
        time hour minute second week month year today tonight weekend holiday birthday party
        job work business company team office project meeting plan idea problem question answer
        reason fact truth story news information system program app keyboard glosskey gloss glossy
        theme themes font fonts sound haptic haptics ripple ripples blur glass transparent dark
        light color colors blue pink orange lavender arctic sunset twilight crystal smooth fast
    """.trimIndent()

    // Oxford Collocations Dictionary A–Z headwords & everyday English forms
    private val rawOxfordAZ = """
        abandon abandoned abandonment ability able abolish absence absent absolute absolutely absorb
        absorption abstract absurd abundance abundant abuse academic academy accelerate acceleration
        accent accept acceptable acceptance access accessible accident accidental accidentally
        accommodate accommodation accompany accomplish accomplishment accord accordance according
        accordingly account accountable accountant accounting accumulate accumulation accuracy accurate
        accurately accusation accuse achieve achievement acid acknowledge acknowledgment acquire
        acquisition across act action active actively activist activity actor actress actual actually
        adapt adaptation add addition additional additionally address adequate adequately adjust
        adjustment administer administration administrative administrator admire admiration admit
        admission adopt adoption adult advance advanced advancement advantage adventure advertise
        advertisement advertising advice advise adviser advisor advocate affair affect affection
        afford affordable afraid africa african after afternoon afterwards again against age aged
        agency agenda agent aggressive aggressively ago agree agreement agriculture ahead aid aide
        aim air aircraft airline airport aisle alarm album alcohol alcoholic alert alien alike
        alive all allege alleged allegedly alliance allied allow allowance ally almost alone along
        alongside aloud alphabet already also alter alteration alternative alternatively although
        altogether always amateur amaze amazed amazing ambition ambitious ambulance among amongst
        amount ample amuse amusement analyse analysis analyst analyze ancestor ancient and anger
        angle angry angrily animal ankle anniversary announce announcement annoy annoyed annoying
        annual annually anonymous another answer anticipate anxiety anxious anxiously any anybody
        anyhow anyone anything anyway anywhere apart apartment apologize apology apparent apparently
        appeal appear appearance appetite applaud applause apple applicant application apply appoint
        appointment appreciate appreciation approach appropriate appropriately approval approve
        approximate approximately april arch architect architecture archive area arena argue argument
        arise arm armed arms army around arrange arrangement array arrest arrival arrive arrow art
        article artificial artist artistic as ash ashamed aside ask asleep aspect assault assemble
        assembly assert assertion assess assessment asset assign assignment assist assistance
        assistant associate associated association assume assumption assure astonish astonished
        astonishing athlete athletic atmosphere atom atomic attach attached attachment attack attempt
        attend attendance attention attitude attorney attract attraction attractive attribute audience
        august aunt author authority authorize auto automatic automatically autumn auxiliary available
        avenue average avoid avoidance awake award aware awareness away awful awfully awkward

        baby back background backing backup backward backwards bacon bacteria bad badly badge bag
        baggage bake baker bakery balance balanced balcony bald ball ballet balloon ballot ban band
        bandage bang bank banker banking bankruptcy bar barbecue bare barely bargain bark barn
        barrel barrier base baseball based basement basic basically basis basket basketball bat bath
        bathroom battery battle bay be beach beam bean bear beard beast beat beautiful beautifully
        beauty became because become becoming bed bedroom bee beef beer before beg began begin
        beginner beginning behalf behave behavior behaviour behind being belief believe bell belong
        belongings below belt bench bend beneath beneficial benefit bent beside besides best bet
        better between beyond bias bible bicycle bid big bike bill billion bin bind biography
        biological biology bird birth birthday biscuit bit bite bitter bitterly bizarre black blade
        blame blank blanket blast bleed blend bless blessing blind blindly blink block blog blonde
        blood bloody bloom blossom blow blue bluff blunt blur blurred blurry board boast boat body
        boil boiling bold boldly bolt bomb bombing bond bone bonus book booking booklet boom boost
        boot booth border bore bored boring born borrow boss both bother bottle bottom bounce bound
        boundary bow bowl box boxer boxing boy boyfriend bracket brain brake branch brand brave
        bravely breach bread break breakdown breakfast breakthrough breast breath breathe breathing
        breed breeze brew brick bride bridge brief briefly bright brightly brilliant brilliantly bring
        british broad broadcast broadly broke broken bronze brook broom brother brought brown brush
        brutal bubble buck bucket budget buffalo buffer bug build builder building bulb bulk bull
        bullet bulletin bump bunch bundle burden bureau bureaucracy burger burial burn burning burst
        bury bus bush business businessman businesswoman busy but butcher butter butterfly button
        buy buyer buzz by bypass

        cab cabin cabinet cable cafe cage cake calculate calculation calendar calf call calm calmly
        came camera camp campaign campus can canal cancel cancellation cancer candidate candle
        candy cane cannon cannot canoe canvas canyon cap capable capacity cape capital captain
        capture car carbon card cardboard care career careful carefully careless cargo carpet
        carriage carrier carrot carry cart cartoon carve case cash casino cast castle casual
        casually cat catalog catalogue catch category cater catholic cattle caught cause caution
        cautious cave cease ceiling celebrate celebration celebrity cell cellar cement cemetery
        census cent center central centre century ceramic cereal ceremony certain certainly certainty
        certificate chain chair chairman challenge challenging chamber champagne champion championship
        chance change changeable channel chaos chaotic chapter character characteristic characterize
        charge charity charm charming chart charter chase chat cheap cheaply cheat check cheek
        cheer cheerful cheerfully cheese chef chemical chemist chemistry cheque cherry chest chew
        chicken chief chiefly child childhood childish children chill chilly chimney chin china
        chip chocolate choice choir choose chop chorus chose chosen christian christmas chronic
        chunk church cigarette cinema circle circuit circular circulate circulation circumstance
        cite citizen citizenship city civic civil civilian civilization claim clamp clan clap clarify
        clarity clash class classic classical classification classify classroom clause claw clay clean
        cleaner cleanly clear clearly clerk clever client cliff climate climb cling clinic clinical
        clip cloak clock clone close closely closer closest closet cloth clothe clothes clothing
        cloud cloudy club clue clumsy cluster clutch coach coal coalition coast coastal coat code
        coffee cognitive coil coin coincide coincidence cold coldly collapse collar colleague collect
        collection collective collector college collision colonial colony color colored colorful colour
        column columnists comb combat combination combine come comedy comfort comfortable comfortably
        comic command commander commemorate commence comment commentary commerce commercial commission
        commit commitment committee common commonly communicate communication community compact
        companion company comparable compare comparison compartment compel compete competence
        competent competition competitive competitor complain complaint complete completely completion
        complex complexity compliance complicate complicated component compose composer composite
        composition compound comprehensive comprise compromise compulsory compute computer conceal
        concede conceive concentrate concentration concept conception concern concerned concerning
        concert conclude conclusion concrete condemn condition conduct confer conference confess
        confession confidence confident confidential confirm confirmation conflict confront confusion
        congratulate congress connect connection conquer conscience conscious consciousness
        consecutive consensus consent consequence consequent consequently conservation conservative
        consider considerable considerably consideration consist consistent consistently console
        consolidate constant constantly constitute constitution constitutional constrain constraint
        construct construction consult consultant consultation consume consumer consumption contact
        contain container contaminate contemporary contempt contend content contest context
        continent continental continual continually continue continued continuing continuous
        contract contradict contradiction contrary contrast contribute contribution control
        controversial controversy convenience convenient convention conventional conversation
        conversely convert convey convict conviction convince convinced convincing cook cookie
        cooking cool coolly cooperate cooperation coordinate coordination cop cope copper copy
        copyright cord core corn corner corporate corporation correct correction correctly
        correlate correlation correspond correspondence correspondent corridor corrupt corruption
        cost costly costume cottage cotton couch cough could council counsel counselor count
        counter counter-part counterpart country countryside county couple courage courageous course
        court courtesy cousin cover coverage cow coward crack cradle craft crash crate crawl crazy
        cream create creation creative creativity creator creature credibility credible credit creek
        creep crew cricket crime criminal crisis crisp criteria criterion critic critical
        critically criticism criticize crop cross crossing crowd crowded crown crucial crudely
        cruel cruelty cruise crumb crunch crush crust cry crystal cube cubic cue cuisine cultivate
        cultural culture cup cupboard curb cure curiosity curious curiously curl curly currency
        current currently curriculum curry curse curtain curve cushion custom customer customize
        customs cut cute cycle cycling cyclist

        dad daddy daily dairy dam damage damp dance dancer dancing danger dangerous dangerously
        dare dark darken darkness darling dart dash data database date daughter dawn day daylight
        dead deadline deadly deaf deal dealer dealing dear death debate debt decade decay deceive
        december decent decide decision decisive deck declare declaration decline decorate
        decoration decrease dedicate dedicated dedication deed deep deeply deer defeat defend
        defendant defense defensive deficit define definite definitely definition degree delay
        delegate delegation delete deliberate deliberately delicate delicious delight delighted
        delightful deliver delivery demand democracy democrat democratic demonstrate demonstration
        denial dense density dentist deny depart department departure depend dependent depending
        deposit depress depressed depressing depression depth derive describe description desert
        deserve design designer desire desk desperate desperately despite dessert destination
        destiny destroy destruction detail detailed detect detection detective determine
        determined develop developer developing development device devil devise devote devoted
        diagram dial dialogue diamond diary dictate dictionary did die diet differ difference
        different differently difficult difficulty dig digest digital dignity dilemma dimension
        diminish dine dining dinner dip diplomat diplomatic direct direction directly director
        directory dirt dirty disability disable disabled disadvantage disagree disagreement disappear
        disappoint disappointed disappointing disappointment disaster disastrous disc discard
        discipline disclose disclosure discount discourage discover discovery discuss discussion
        disease disgrace disgust disgusted disgusting dish disk dislike dismiss disorder display
        disposal dispose dispute disrupt disruption dissolve distance distant distinct distinction
        distinctive distinguish distort distract distress distribute distribution district disturb
        disturbance dive diverse diversity divide dividend divine division divorce do dock doctor
        document documentary does dog doll dollar domain domestic dominant dominate donate donation
        done donkey donor door doorstep dose dot double doubt doubtful dough dove down download
        downstairs downtown downward dozen draft drag dragon drain drama dramatic dramatically
        drank draw drawer drawing dread dreadful dream dress dressed drift drill drink drip drive
        driver driveway driving drop drought drove drown drug drum drunk dry duck due dull dumb
        dump duplicate durable duration during dust dusty duty dwarf dwell dying dynamic

        each eager eagerly eagle ear early earn earnings earth earthquake ease easily east eastern
        easy eat echo ecological ecology economic economical economics economist economy edge
        edit edition editor educate education educational effect effective effectively efficiency
        efficient effort egg eight eighteen eighth eighty either elaborate elbow elder elderly
        elect election electric electrical electricity electronic element elementary elephant
        elevate elevator eleven eligible eliminate elite else elsewhere email embarrass embarrassed
        embarrassing embarrassment embassy embed embrace emerge emergency emission emit emotion
        emotional emotionally emphasis emphasize empire employ employee employer employment empty
        enable enact enclose encounter encourage encouragement end endless endorse endorsement
        endure enemy energetic energy enforce enforcement engage engaged engagement engine engineer
        engineering enhance enjoy enjoyable enjoyment enlarge enormous enormously enough enquiry
        enrich enroll ensure enter enterprise entertain entertaining entertainment enthusiasm
        enthusiastic entire entirely entitle entrance entry envelope environment environmental
        envision envy episode equal equality equally equation equip equipment equivalent era erase
        erect erode erosion error erupt eruption escalate escape especially essay essential
        essentially establish establishment estate estimate eternal ethic ethical ethics ethnic
        european evaluate evaluation even evening event eventually ever every everybody everyday
        everyone everything everywhere evidence evident evidently evil evoke evolution evolve exact
        exactly exaggerate exaggeration exam examination examine example exceed excellent except
        exception exceptional excess excessive exchange excite excited excitement exciting exclude
        excluding exclusive exclusively excuse execute execution executive exercise exhaust
        exhausted exhibit exhibition exist existence existing exit exotic expand expansion expect
        expectation expedition expense expensive experience experienced experiment experimental
        expert expertise expire explain explanation explicit explicitly explode exploit exploration
        explore explorer explosion explosive export expose exposure express expression extend
        extension extensive extent external extra extract extraordinary extreme extremely eye eyebrow

        fabric face facilitate facility fact factor factory faculty fade fail failure faint fair
        fairly fairy faith faithful fake fall false fame familiar familiarity family famous fan
        fancy fantastic fantasy far fare farewell farm farmer farming fashion fashionable fast fasten
        fat fatal fate father fatigue fault faulty favor favorite favour favourite fax fear fearful
        feasible feast feat feather feature february federal federation fee feed feedback feel
        feeling feet fell fellow fellowship female fence ferry fertile festival fetch fever few
        fiber fibre fiction field fierce fiercely fifteen fifth fifty fight fighter figure file
        fill film filter final finally finance financial find finding fine finely finger finish
        finished fire firm firmly first fiscal fish fisherman fishing fist fit fitness five fix
        fixed fixture flag flame flash flat flavor flavour flaw flawed flee fleet flesh flew flex
        flexible flight fling flip float flock flood floor flour flourish flow flower fluent fluid
        flush flute fly foam focus fog fold folk follow follower following fond food fool foolish
        foot football footage footstep for forbid force forecast forehead foreign foreigner forest
        forever forget forgive fork form formal formally format formation former formerly formula
        fort forth forthcoming fortunate fortunately fortune forty forum forward fossil foster
        fought foul found foundation founder fountain four fourteen fourth fox fraction fragile
        fragment frame framework franchise frank frankly fraud free freedom freely freeze freight
        french frequency frequent frequently fresh freshly friction friday fridge friend friendly
        friendship fright frighten frightened frightening frog from front frontier frost frosted
        frown froze frozen fruit frustrate frustrated frustrating frustration fry fuel fulfill
        full fully fun function functional fund fundamental fundamentally funding funeral funny
        fur furious furiously furnace furnish furniture further furthermore fury fuse fusion future

        gadget gain galaxy gallery gallon gamble game gang gap garage garbage garden garlic garment
        gas gasoline gasp gate gather gathering gauge gave gay gaze gear gender gene general
        generally generate generation generous generously genetic genius gentle gently genuine
        genuinely geography geometry germ german gesture get ghost giant gift gifted giggle ginger
        girl girlfriend give given glad gladly glance glare glass glasses gleam glide glimpse
        glitter global globe gloom gloomy glory glove glow glowing glue go goal goat god gold
        golden golf gone good goodbye goods goose gorgeous gossip got govern government governor
        grab grace graceful grade gradual gradually graduate graduation grain gram grammar grand
        grandfather grandmother grant grape graph graphic grasp grass grateful gratefully grave
        gravity gray graze grease great greatly greed greedy green greet greeting grew grey grid
        grief grieve grill grim grin grind grip groan grocery groom groove ground group grow
        growing growth guarantee guard guardian guess guest guidance guide guideline guilt guilty
        guitar gulf gun gut guy gym gymnasium

        habit habitat hack hail hair hairy half hall halt hammer hand handful handle handling hang
        happen happening happily happiness happy harass harassment harbor harbour hard hardly
        hardship hardware harm harmful harmless harmony harness harsh harshly harvest haste hasty
        hat hatch hate hatred haul have haven having hawk hay hazard hazardous he head headache
        headline headquarters heal health healthy heap hear hearing heart heat heater heaven heavy
        heavily hedge heel height heighten heir held helicopter hell hello helmet help helpful
        helpless hemisphere hen hence her herb herd here heritage hero heroic hesitate hesitation
        hey hi hidden hide high highlight highly highway hike hill him himself hint hip hire his
        historian historic historical history hit hitch hobby hockey hold holder hole holiday
        hollow holy home homeland homeless homework honest honestly honesty honey honor honour
        hook hop hope hopeful hopefully hopeless horizon horizontal horn horrible horror horse
        hospital host hostile hot hotel hour hourly house household housing hover how however
        huge hugely human humanity humble humor humour hundred hung hunger hungry hunt hunter
        hunting hurdle hurl hurricane hurry hurt husband hush hut hybrid hypothesis

        ice icon idea ideal ideally identical identification identify identity ideology idiom idiot
        idle if ignore ill illegal illness illustrate illustration image imagery imagination imagine
        immediate immediately immense immensely immigrant immigration immune impact impair impart
        impatient implement implementation implication imply import importance important importantly
        impose impossible impress impressed impression impressive improve improvement impulse in
        inability inadequate inappropriate incentive incident incidentally incline include including
        income incompatible incomplete incorporate increase increasingly incredible incredibly
        incur indeed independence independent independently index indicate indication indicator
        indifferent indirect individual individually indoor induce industrial industry inevitable
        inevitably infant infect infection infer inference inferior infinite inflation influence
        influential inform informal information ingredient inhabit inhabitant inherent inherit
        initial initially initiate initiative inject injection injure injury ink inland inner
        innocent innovation innovative input inquire inquiry insect insert inside insight insist
        inspect inspection inspector inspiration inspire install installation instance instant
        instantly instead instinct institute institution institutional instruct instruction
        instructor instrument instrumental insult insurance intact integrate integration integrity
        intellect intellectual intelligence intelligent intend intense intensely intensity intensive
        intent intention interact interaction interest interested interesting interfere interference
        interior internal international internet interpret interpretation interrupt interruption
        interval intervene intervention intimate into introduce introduction invade invasion invent
        invention inventor invest investigate investigation investigator investment investor
        invisible invitation invite involve involved involvement inward iron irony irrelevant
        irritate island isolate isolated isolation issue it item its itself ivory

        jacket jail jam january jar jaw jazz jealous jealousy jeans jelly jerk jet jewel jewelry
        job join joint jointly joke jolly journal journalism journalist journey joy joyful judge
        judgment judicial jug juice juicy july jump junction june jungle junior junk jury just
        justice justify juvenile keen keep keeper kept kernel kettle key keyboard kick kid kidnap
        kidney kill killer killing kilometer kilometre kin kind kindly kindness king kingdom kiss
        kit kitchen kite kitten knee kneel knew knife knight knit knob knock knot know knowing
        knowledge known koala lab label labor laboratory labour lace lack ladder lady laid lake
        lamb lame lamp land landing landlord landmark landscape lane language lantern lap laptop
        large largely laser last late lately later latest latin latter laugh laughter launch
        laundry lavatory law lawn lawsuit lawyer lay layer layout lazy lead leader leadership
        leading leaf leaflet league leak lean leap learn learned learning lease least leather
        leave lecture lecturer led ledge left leg legacy legal legally legend legendary legislation
        legislative legislator legitimate leisure lemon lend length lengthen lens less lesser
        lesson let lethal letter level lever liability liable liberal liberate liberty library
        license licence lick lid lie life lifestyle lifetime lift light lighten lightly lightning
        like likelihood likely likewise limb limit limitation limited limp line linear linen liner
        linger link lion lip liquid list listen listener literally literary literature little live
        lively liver living load loaf loan lobby local locally locate location lock lodge log
        logic logical logo lonely long longstanding look loop loose loosely loot lord lorry lose
        loser loss lost lot lots loud loudly lounge love lovely lover loving low lower loyal loyalty
        luck luckily lucky luggage lump lunch lung lure lush luxury lying lyric

        machine machinery mad madam made magazine magic magical magnet magnetic magnificent maid
        mail main mainly maintain maintenance major majority make maker makeup male mall mama
        manage management manager mandate mandatory maneuver mango manifest manipulate manipulation
        mankind manner manor mansion manual manually manufacture manufacturer many map maple
        marathon marble march margin marginal marine mark marker market marketing marriage married
        marry marshal marvelous marvellous mask mass massacre massive master masterpiece match mate
        material math mathematical mathematics matter mature maturity maximum may maybe mayor maze
        me meadow meal mean meaning meaningful means meanwhile measure measurement meat mechanic
        mechanical mechanism medal media medical medicine medieval medium meet meeting melt member
        membership memo memorial memory men mend mental mentally mention menu merchant mercy mere
        merely merge merit merry mesh mess message messenger messy metal meter method metre
        metric metropolitan mice microphone microscope mid middle midnight midst might mighty mild
        mildly mile military milk mill millennium millimeter million mind mine mineral minimal
        minimize minimum minister ministry minor minority minus minute miracle mirror miserable
        misery mislead miss missile missing mission mistake mistaken mix mixed mixture mobile
        mobility mock mode model moderate modern modest modify module moist moisture mold molecule
        moment momentum monday money monitor monk monkey monster month monthly mood moon moral
        morale morality more moreover morning mortal mortgage mosaic mosque mosquito most mostly
        mother motion motivate motivation motive motor motorway mount mountain mouse mouth move
        movement movie much mud muddy mug multiple multiply mum murder murmur muscle museum
        mushroom music musical musician must mustard mute mutter mutual mutually my myself mystery
        myth

        nail naive naked name namely nap napkin narrow narrowly nasty nation national nationality
        native natural naturally nature naughty naval navigate navigation navy near nearby nearly
        neat neatly necessary necessarily necessity neck need needle negative negatively neglect
        negotiate negotiation neighbor neighbour neighborhood neighbourhood neither nephew nerve
        nervous nervously nest net network neutral never nevertheless new newly news newsletter
        newspaper next nice nicely nick nickname niece night nightmare nine nineteen ninety ninth
        nitrogen no noble nobody nod noise noisy nominal nominate nomination none nonetheless
        nonsense noodle noon nor norm normal normally north northern nose not notable notably
        note notebook nothing notice noticeable notify notion notorious noun nourish novel
        novelist november now nowadays nowhere nuclear nuisance number numerous nurse nursery
        nut nutrition nylon oak oar oasis oath obey object objection objective obligation oblige
        obscure observation observe observer obsess obsession obstacle obtain obvious obviously
        occasion occasional occasionally occupation occupy occur occurrence ocean october odd
        odds odor odour of off offend offender offense offensive offer offering office officer
        official officially offset offshore often oil okay old olive olympic omit on once one
        ongoing onion online only onto open openly opera operate operating operation operational
        operator opinion opponent opportunity oppose opposed opposite opposition opt optical
        optimism optimistic option optional or oral orange orbit orchard orchestra order orderly
        ordinary organ organic organism organization organize orientation origin original
        originally originate ornament orphan other otherwise ought our ours ourselves out
        outbreak outcome outdoor outdoors outer outfit outing outlet outline outlook output
        outrage outright outset outside outstanding oval oven over overall overcome overflow
        overhead overlap overlook overnight oversee overseas overtake overthrow overview owe
        owing owl own owner ownership ox oxygen oyster

        pace pack package packet pad paddle page paid pain painful painfully paint painter
        painting pair palace pale palm pan panel panic pant pants papa paper parade paradox
        paragraph parallel paralyze parameter parcel pardon parent parental park parking
        parliament parliamentary part partial partially participant participate participation
        particle particular particularly partly partner partnership party pass passage passenger
        passing passion passionate passive passport past pasta paste pastry pat patch patent path
        patience patient patiently patrol patron pattern pause pave pavement paw pay payment
        peace peaceful peacefully peach peak peanut pear pearl peasant peculiar pedal pedestrian
        peel peer peg pen penalty pencil pending penetrate penguin peninsula penny pension people
        pepper per perceive percent percentage perception perch perfect perfectly perform
        performance performer perfume perhaps peril period periodic permanent permanently
        permission permit persist persistent person personal personality personally personnel
        perspective persuade persuasion pest pet petition petrol petroleum petty phase phenomenon
        philosopher philosophy phone photo photograph photographer photography phrase physical
        physically physician physics piano pick pickle picnic picture pie piece pier pierce pig
        pigeon pile pill pillar pillow pilot pin pinch pine pineapple pink pint pioneer pipe
        pistol pit pitch pitcher pity pizza place plain plainly plan plane planet plank plant
        plantation plaster plastic plate plateau platform play player playground plea plead
        pleasant pleasantly please pleased pleasing pleasure pledge plenty plot plough plow plug
        plunge plural plus pocket pod poem poet poetic poetry point pointed poison poisonous pole
        police policeman policy polish polite politely political politician politics poll
        pollute pollution polo pond ponder pool poor poorly pop popcorn pope popular popularity
        populate population porch pork port portable portal porter portion portrait portray pose
        position positive positively possess possession possibility possible possibly post
        poster postpone pot potato potential potentially pottery pouch poultry pound pour poverty
        powder power powerful practical practically practice practise praise pray prayer preach
        precede precedent precious precise precisely precision predator predict prediction
        predominantly prefer preferable preferably preference pregnant prejudice preliminary
        premier premise premium preparation prepare prescribed presence present presentation
        preserve preside president presidential press pressure presumably presume pretend pretty
        prevail prevalent prevent prevention previous previously prey price pride priest primary
        primarily prime primitive prince princess principal principle print printer prior priority
        prison prisoner privacy private privately privilege privileged prize pro probable probably
        probe problem problematic procedure proceed proceedings process processing procession
        proclaim produce producer product production productive productivity profession
        professional professor profile profit profitable profound profoundly program programme
        progress progressive prohibit project projection prominent promise promising promote
        promotion prompt promptly prone pronounce pronunciation proof propaganda proper properly
        property proportion proposal propose proposition prosecute prosecution prospect prosper
        prosperity prosperous protect protection protective protein protest protocol proud proudly
        prove provide provided provider province provincial provision provoke proximity
        psychology pub public publication publicity publicly publish publisher pudding puddle
        pull pulse pump pumpkin punch punctual punish punishment pupil puppet purchase pure
        purely purple purpose pursue pursuit push put puzzle pyramid

        qualify quality quantify quantity quarrel quart quarter quarterly queen queer quest
        question questionable questionnaire queue quick quickly quiet quietly quit quite quiz
        quota quotation quote rabbit race racial racism racist rack radar radiant radiate radiation
        radical radically radio radish radius raft rage raid rail railroad railway rain rainbow
        rainy raise rake rally ram ranch random randomly range rank rapid rapidly rare rarely
        rat rate rather rating ratio rational raw ray razor reach react reaction read reader
        readily reading ready real realistic realistically reality realize really realm reap rear
        reason reasonable reasonably reasoning reassure rebel rebellion rebuild recall receipt
        receive receiver recent recently reception recipe recipient reckless recognize recognition
        recommend recommendation reconcile record recorder recording recover recovery recruit
        recruitment rectangle rectangular recur recycle red reduce reduction reed reef reel refer
        referee reference referendum refine reflect reflection reform refrain refresh refrigerator
        refuge refugee refund refusal refuse regain regard regarding regardless regime region
        regional register registration regret regular regularly regulate regulation rehabilitate
        reign reinforce reject rejection relate related relation relationship relative relatively
        relax relaxation release relevant reliable reliance relief relieve religion religious
        rely remain remainder remaining remains remark remarkable remarkably remedy remember
        remind reminder remote remotely removal remove render renew renewal rent rental repair
        repeat repeated repeatedly replace replacement reply report reporter represent
        representation representative reproduce reproduction republic republican reputation
        request require requirement rescue research researcher resemble resentment reserve
        reservoir reside residence resident residential resign resignation resist resistance
        resolve resort resource respect respective respectively respond response responsibility
        responsible rest restaurant restore restrain restraint restrict restriction result
        resume retail retain retire retirement retreat return reveal revelation revenge revenue
        reverse review revise revision revive revolution revolutionary reward rhetoric rhythm rib
        ribbon rice rich richly rid riddle ride rider ridge ridiculous rifle right rightly rigid
        rim ring rinse riot rip ripe ripple rise risk risky ritual rival rivalry river road roar
        roast rob robber robbery robe robot robust rock rocket rod rode role roll roller roman
        romance romantic roof room root rope rose rot rotate rotation rotten rough roughly round
        route routine routinely row royal royalty rub rubber rubbish ruby rude rudely rug rugby
        ruin rule ruler rumor rumour run runner running runway rural rush rust rusty

        sack sacred sad sadly sadness safe safely safety said sail sailing sailor saint sake salad
        salary sale salmon salon salt salty same sample sanction sand sandwich sandy sane sang
        sank santa satellite satisfaction satisfactory satisfy satisfied satisfying saturday sauce
        saucer sausage save saving savings saw say saying scale scan scandal scar scarce scarcely
        scare scared scary scatter scenario scene scenery scent schedule scheme scholar
        scholarship school science scientific scientist scissors scold scoop scope score scorn
        scout scramble scrap scrape scratch scream screen screw script scroll scrub sculpture
        sea seal seam search season seasonal seat second secondary secondly secret secretary
        secretly section sector secure security see seed seek seem seemingly seen segment seize
        seldom select selection self selfish sell seller senate senator send senior sense
        sensible sensitive sensitivity sentence separate separately separation september sequence
        series serious seriously servant serve server service session set setting settle
        settlement seven seventeen seventh seventy several severe severely sew sex sexual shade
        shadow shady shaft shake shall shallow shame shape share shareholder shark sharp sharply
        shatter shave shawl she shear shed sheep sheer sheet shelf shell shelter shepherd shield
        shift shine shiny ship shirt shiver shock shocked shocking shoe shoot shooting shop
        shopping shore short shortage shortly shorts shot should shoulder shout shove show shower
        shrank shred shriek shrill shrimp shrink shrug shrunk shut shuttle shy sibling sick
        sickness side sidewalk sideways siege sigh sight sign signal signature significance
        significant significantly silence silent silently silk silly silver similar similarly
        simple simply simulate simulation simultaneous simultaneously sin since sincere sincerely
        sing singer single sink sip sir sister sit site situation six sixteen sixth sixty size
        skate sketch ski skill skilled skillful skin skip skirt skull sky slam slang slap slash
        slate slave slavery sled sleep sleepy sleeve slice slide slight slightly slim sling slip
        slipper slippery slit slogan slope slot slow slowly slug slum slump slung small smart
        smash smell smile smoke smooth smoothly snack snag snail snake snap snatch sneak sneeze
        sniff snow snowy snug soak soap soar sob soccer social socially society sock socket soda
        sofa soft softly software soil solar sold soldier sole solely solemn solid solitary
        solo solution solve some somebody somehow someone something sometimes somewhat somewhere
        son song soon sophisticated sore sorrow sorry sort soul sound soup sour source south
        southern southwest souvenir sovereign sow space spacecraft spacious spade span spanish
        spare spark sparkle sparrow spatial speak speaker special specialist specialize specialty
        species specific specifically specification specify specimen spectacle spectacular
        spectator spectrum speculation speech speed spell spelling spend spending sphere spice
        spicy spider spike spill spin spinach spine spiral spirit spiritual spit spite splash
        splendid split spoil spoke spoken spokesman sponge sponsor sponsorship spoon sport spot
        spouse spray spread spring sprinkle sprint sprout spur spy squad square squash squat
        squeeze squirrel stab stability stable stack stadium staff stage stagger stain stair
        stake stale stalk stall stamp stand standard standing star stare stark start startle
        starve state statement static station statistical statistics statue status stay steady
        steadily steak steal steam steel steep steeply steer stem step stereo stern stick sticky
        stiff stiffly still stimulate stimulus sting stink stir stitch stock stocking stomach
        stone stood stool stoop stop storage store stork storm stormy story stout stove straight
        strain strange strangely stranger strap straw strawberry stray streak stream street
        strength strengthen stress stretch strict strictly stride strike striking string strip
        stripe strive stroke stroll strong strongly struck structural structure struggle strung
        stubborn stuck student studio study stuff stumble stump stun stunning stupid sturdy
        style stylish subject subjective submit subsequent subsequently substance substantial
        substantially substitute subtle suburb suburban succeed success successful successfully
        such suck sudden suddenly sue suffer suffering sufficient sufficiently sugar suggest
        suggestion suicide suit suitable suite suited sulfur sum summarize summary summer summit
        sun sunday sunflower sunlight sunny sunrise sunset sunshine super superb superficial
        superior supermarket supervise supervision supervisor supper supplement supply support
        supporter supportive suppose supposed supposedly suppress supreme sure surely surface
        surgeon surgery surname surplus surprise surprised surprising surprisingly surrender
        surround surrounding survey survival survive survivor suspect suspend suspicion
        suspicious sustain sustainable swallow swamp swan swap swarm sway swear sweat sweater
        sweep sweet sweetly swell swept swift swiftly swim swimmer swimming swing switch sword
        swore sworn syllable symbol symbolic sympathetic sympathy symptom syndrome synonym system
        systematic

        table tablet tackle tact tag tail tailor take tale talent talented talk tall tame tan
        tangle tank tap tape target tariff task taste tasty taught tax taxi tea teach teacher
        teaching team tear tease technical technique technological technology tedious teenager
        teeth telecommunications telephone telescope television tell temper temperature temple
        temporary temporarily tempt temptation ten tenant tend tendency tender tennis tense
        tension tent tenth term terminal terminate terms terrace terrible terribly terrific
        terrify territory terror terrorism terrorist test testify testimony text textbook textile
        texture than thank thankful thankfully thanks that the theater theatre theft their theirs
        them theme themselves then theology theoretical theory therapist therapy there thereafter
        thereby therefore these thesis they thick thickly thickness thief thigh thin thing think
        thinking third thirst thirsty thirteen thirty this thorn thorough thoroughly those though
        thought thoughtful thoughtless thousand thread threat threaten three threshold threw
        thrift thrill thrilled thrilling thrive throat throb throne throng through throughout
        throw thrown thrust thumb thump thunder thursday thus tick ticket tickle tide tidy tie
        tiger tight tightly tile till tilt timber time timeline timely timetable timid tin tiny
        tip tiptoe tire tired tiresome tissue title to toad toast tobacco today toddler toe
        together toil toilet token told tolerate tolerant toll tomato tomb tomorrow ton tone
        tongue tonight too took tool tooth top topic torch tore torn tornado tortoise toss total
        totally touch tough tour tourism tourist tournament tow toward towards towel tower town
        toxic toy trace track tractor trade trademark tradition traditional traffic tragedy tragic
        trail trailer train trainee trainer training trait traitor tram tramp trample tranquil
        transaction transfer transform transformation transit transition translate translation
        transmission transmit transparent transplant transport transportation trap trash trauma
        travel traveler traveller tray tread treasure treasurer treasury treat treatment treaty
        tree trek tremble tremendous tremendously trend trial tribe tribunal tribute trick
        trigger trim trio trip triple triumph trivial trolley troop trophy tropical trouble
        troublesome trousers trout truck true truly trump trumpet trunk trust truth try tub tube
        tuck tuesday tug tulip tumble tummy tuna tune tunnel turbine turf turkey turmoil
        turn turning turtle tutor twelve twenty twice twig twilight twin twine twinkle twist two
        tycoon type typical typically typewriter typical tyrant ugly ultimate ultimately umbrella
        unable unaware unbearable unbelievable uncertain uncertainty uncle uncomfortable uncommon
        unconscious under undergo undergraduate underground underline underlying undermine
        understand understanding undertake undertaking undo undoubtedly uneasy unemployed
        unemployment unexpected unexpectedly unfair unfairly unfortunate unfortunately unhappy
        uniform unify union unique unit unite united unity universal universe university unjust
        unknown unless unlike unlikely unload unlock unlucky unnecessary unpleasant unplug
        unpopular unreasonable unrelated unreliable unsafe unsatisfactory unstable until unusual
        unusually unwilling up update upgrade uphold upon upper upright uproar upset upside
        upstairs upstate upstream uptake uptown upward urban urge urgent urgently us usage use
        used useful useless user usual usually utility utilize utter utterly

        vacant vacation vaccine vacuum vague vaguely vain valid validity valley valuable value
        valve van vanish vanity vapor vapour variable variance variant variation varied variety
        various vary vase vast vastly vat vault vector vegetable vegetarian vehicle veil vein
        velvet vendor veneer vengeance venom venture venue verb verbal verdict verify versatile
        verse version versus vertical vertically very vessel vest veteran veto via viable
        vibrant vibrate vibration vice vicinity vicious victim victory video view viewer viewpoint
        vigor vigorous viking villa village villain vine vinegar vineyard vintage violate
        violation violence violent violently violet violin virtual virtually virtue virus visa
        visible visibly vision visit visitor visual visually vital vitamin vivid vividly vocal
        vocational voice void volcano volley volleyball volt voltage volume voluntary volunteer
        vote voter voucher vow vowel voyage vulgar vulnerable

        wade wafer wag wage wagon waist wait waiter waitress wake waken walk walker wall wallet
        wander want war ward wardrobe ware warehouse warfare warm warmly warmth warn warning
        warrant warranty warrior wary wash washer waste wasteful watch watcher water waterfall
        waterproof wave waver wax way we weak weaken weakness wealth wealthy weapon wear weary
        weather weave web website wedding wedge wednesday weed week weekday weekend weekly weep
        weigh weight weird welcome weld welfare well went wept were west western wet whale what
        whatever wheat wheel wheeze when whenever where whereas whereby wherever whether which
        whichever whiff while whim whimper whip whirl whisk whisker whiskey whisper whistle white
        who whoever whole wholly whom whose why wicked wide widely widen widespread widow width
        wield wife wild wildly wildlife will willing willingly willingness willow win wind window
        windy wine wing wink winner winter wipe wire wireless wisdom wise wisely wish wit witch
        with withdraw withdrawal wither withhold within without witness witty wizard woke wolf
        woman womb women won wonder wonderful wonderfully wood wooden woods wool woolen word
        work worker working workout workshop world worldwide worm worn worried worry worrying
        worse worship worst worth worthless worthwhile worthy would wound wove wrap wrath wreath
        wreck wrench wrestle wriggle wrinkle wrist write writer writing written wrong wrongly wrote
        wrought yacht yard yarn yawn year yearly yell yellow yes yesterday yet yield yoga yogurt
        yoke yolk you young youngster your yours yourself yourselves youth youthful zeal zealous
        zebra zero zest zigzag zinc zip zipper zodiac zone zoo zoology zoom
    """.trimIndent()

    /**
     * Authentic Oxford Collocations Dictionary bigram associations (`previousWord -> nextSuggestions`).
     * Supports intelligent next-word prediction & collocation tie-breaking during autocorrect.
     */
    val collocations: Map<String, List<String>> by lazy {
        mapOf(
            // Adjective + Noun & Adverb + Adjective/Verb collocations from Oxford Collocations Dictionary
            "heavy" to listOf("rain", "traffic", "snow", "losses", "burden"),
            "strong" to listOf("wind", "support", "contrast", "feeling", "accent"),
            "bitterly" to listOf("cold", "disappointed", "regret", "complain"),
            "deeply" to listOf("concerned", "sorry", "moved", "affected", "regret"),
            "widely" to listOf("accepted", "used", "known", "available"),
            "highly" to listOf("likely", "recommended", "unlikely", "successful", "effective"),
            "closely" to listOf("related", "linked", "connected", "monitored"),
            "greatly" to listOf("appreciated", "improved", "reduced", "increased"),
            "heavily" to listOf("criticized", "involved", "dependent", "regulated"),
            "seriously" to listOf("injured", "damaged", "concerned", "consider"),
            "strictly" to listOf("forbidden", "prohibited", "limited", "confidential"),
            "fully" to listOf("aware", "understand", "equipped", "recovered"),
            "perfectly" to listOf("clear", "normal", "safe", "understand"),
            "utterly" to listOf("exhausted", "impossible", "ridiculous", "different"),
            "fast" to listOf("food", "asleep", "pace", "lane", "track"),
            "natural" to listOf("disaster", "beauty", "ability", "habitat", "resources"),
            "climate" to listOf("change", "crisis", "policy", "conditions"),
            "public" to listOf("transport", "opinion", "health", "sector", "service"),
            "economic" to listOf("growth", "crisis", "development", "policy"),
            "financial" to listOf("support", "crisis", "advice", "year"),
            "serious" to listOf("problem", "threat", "injury", "doubt", "concern"),
            "great" to listOf("deal", "success", "importance", "pleasure", "idea"),
            "high" to listOf("quality", "level", "standard", "speed", "risk"),
            "low" to listOf("cost", "level", "risk", "income", "price"),
            "clear" to listOf("evidence", "message", "understanding", "view"),
            "close" to listOf("attention", "friend", "relationship", "contact"),
            "common" to listOf("sense", "ground", "practice", "problem"),
            "personal" to listOf("experience", "opinion", "life", "detail"),
            "vital" to listOf("role", "importance", "information", "part"),
            "crucial" to listOf("role", "factor", "step", "decision"),
            "sharp" to listOf("increase", "contrast", "drop", "rise"),
            "rapid" to listOf("growth", "change", "progress", "decline"),
            "vast" to listOf("majority", "amount", "range", "number"),
            "broad" to listOf("range", "outline", "support", "agreement"),
            "narrow" to listOf("margin", "escape", "range", "focus"),
            "prime" to listOf("minister", "example", "time", "concern"),
            "mutual" to listOf("respect", "trust", "understanding", "benefit"),
            "hard" to listOf("work", "copy", "evidence", "time"),

            // Verb + Noun collocations from Oxford Collocations Dictionary
            "make" to listOf("decision", "sense", "progress", "mistake", "effort"),
            "made" to listOf("decision", "progress", "mistake", "sense", "effort"),
            "take" to listOf("steps", "care", "action", "place", "advantage"),
            "took" to listOf("place", "care", "steps", "action", "time"),
            "reach" to listOf("agreement", "conclusion", "compromise", "decision"),
            "reached" to listOf("agreement", "conclusion", "compromise"),
            "pay" to listOf("attention", "visit", "tribute", "price"),
            "paid" to listOf("attention", "tribute", "price", "visit"),
            "solve" to listOf("problem", "mystery", "crisis", "issue"),
            "raise" to listOf("awareness", "money", "questions", "concerns"),
            "face" to listOf("difficulty", "problem", "challenge", "reality"),
            "draw" to listOf("conclusion", "attention", "comparison"),
            "keep" to listOf("promise", "secret", "quiet", "track"),
            "break" to listOf("record", "promise", "news", "habit"),
            "catch" to listOf("cold", "fire", "sight", "attention"),
            "achieve" to listOf("success", "goal", "balance", "results"),
            "acquire" to listOf("knowledge", "skills", "experience"),
            "reduce" to listOf("risk", "stress", "cost", "emissions"),
            "provide" to listOf("information", "support", "evidence", "service"),
            "gain" to listOf("experience", "access", "confidence", "control"),
            "express" to listOf("concern", "gratitude", "opinion", "regret"),
            "give" to listOf("advice", "permission", "birth", "priority"),
            "have" to listOf("access", "confidence", "doubt", "fun"),
            "do" to listOf("research", "homework", "business", "damage"),
            "meet" to listOf("requirements", "needs", "expectations", "deadline"),
            "launch" to listOf("campaign", "product", "investigation", "attack"),
            "pose" to listOf("threat", "risk", "problem", "question"),
            "accept" to listOf("responsibility", "offer", "challenge", "apology"),
            "commit" to listOf("crime", "error", "memory", "resources"),
            "conduct" to listOf("research", "survey", "interview", "study"),
            "create" to listOf("opportunity", "impression", "awareness", "jobs"),
            "deliver" to listOf("speech", "results", "message", "service"),
            "establish" to listOf("link", "relationship", "system", "rules"),
            "follow" to listOf("advice", "instructions", "rules", "example"),
            "hold" to listOf("meeting", "talks", "opinion", "responsibility"),
            "impose" to listOf("sanctions", "ban", "limit", "tax"),
            "lose" to listOf("interest", "control", "patience", "sight"),
            "offer" to listOf("advice", "support", "explanation", "apology"),
            "play" to listOf("role", "part", "music", "game"),
            "promote" to listOf("growth", "peace", "health", "awareness"),
            "set" to listOf("example", "goal", "standard", "record"),
            "share" to listOf("information", "experience", "views", "concern"),
            "show" to listOf("interest", "support", "respect", "signs"),
            "spend" to listOf("time", "money", "energy"),
            "win" to listOf("award", "prize", "support", "election"),

            // Everyday conversational bigrams
            "good" to listOf("morning", "evening", "idea", "luck"),
            "thank" to listOf("you", "goodness", "everyone"),
            "thanks" to listOf("for", "again", "everyone"),
            "how" to listOf("are", "is", "about", "much"),
            "i" to listOf("am", "will", "think", "have"),
            "you" to listOf("are", "can", "have", "should"),
            "we" to listOf("are", "can", "need", "should"),
            "they" to listOf("are", "were", "have", "will"),
            "see" to listOf("you", "soon", "tomorrow"),
            "looking" to listOf("forward", "good", "for"),
            "forward" to listOf("to"),
            "no" to listOf("problem", "doubt", "longer", "way"),
            "in" to listOf("touch", "fact", "addition", "order"),
            "on" to listOf("time", "track", "board", "purpose"),
            "at" to listOf("least", "last", "once", "all"),
            "for" to listOf("example", "instance", "sure", "now"),
            "according" to listOf("to"),
            "due" to listOf("to"),
            "because" to listOf("of", "the", "it"),
            "as" to listOf("well", "soon", "always"),
            "so" to listOf("much", "far", "good", "many"),
            "very" to listOf("much", "good", "well", "important"),
            "really" to listOf("good", "appreciate", "enjoy", "like")
        )
    }

    /**
     * Curated fast-path common English misspellings & Oxford spelling traps.
     * Note: valid English words (like "ill", "id", "were", "well", "its") are intentionally excluded
     * so normal typing is never over-corrected.
     */
    val commonTypos: Map<String, String> = mapOf(
        "teh" to "the",
        "hte" to "the",
        "th" to "the",
        "adn" to "and",
        "nad" to "and",
        "taht" to "that",
        "thta" to "that",
        "htat" to "that",
        "thatt" to "that",
        "waht" to "what",
        "whta" to "what",
        "hwat" to "what",
        "wiht" to "with",
        "wtih" to "with",
        "wih" to "with",
        "yuo" to "you",
        "oyu" to "you",
        "jsut" to "just",
        "jstu" to "just",
        "ahve" to "have",
        "hvae" to "have",
        "haev" to "have",
        "helo" to "hello",
        "helllo" to "hello",
        "heloo" to "hello",
        "hllo" to "hello",
        "gud" to "good",
        "goood" to "good",
        "thnaks" to "thanks",
        "thansk" to "thanks",
        "tahnk" to "thank",
        "thx" to "thanks",
        "plz" to "please",
        "pls" to "please",
        "plese" to "please",
        "pleae" to "please",
        "sory" to "sorry",
        "soory" to "sorry",
        "beacuse" to "because",
        "becuase" to "because",
        "becasue" to "because",
        "becoz" to "because",
        "definately" to "definitely",
        "definatly" to "definitely",
        "definitly" to "definitely",
        "defintely" to "definitely",
        "seperate" to "separate",
        "seperately" to "separately",
        "seperation" to "separation",
        "accomodate" to "accommodate",
        "acommodate" to "accommodate",
        "accomodation" to "accommodation",
        "acommodation" to "accommodation",
        "recieve" to "receive",
        "recieved" to "received",
        "recieving" to "receiving",
        "beleive" to "believe",
        "beleived" to "believed",
        "freind" to "friend",
        "frenid" to "friend",
        "freinds" to "friends",
        "enviroment" to "environment",
        "enviromental" to "environmental",
        "goverment" to "government",
        "govenment" to "government",
        "govrnment" to "government",
        "occured" to "occurred",
        "occuring" to "occurring",
        "commited" to "committed",
        "commiting" to "committing",
        "stoped" to "stopped",
        "runing" to "running",
        "geting" to "getting",
        "puting" to "putting",
        "swiming" to "swimming",
        "occurence" to "occurrence",
        "occurrance" to "occurrence",
        "embarass" to "embarrass",
        "embarassed" to "embarrassed",
        "embarassing" to "embarrassing",
        "embarassment" to "embarrassment",
        "buisness" to "business",
        "busness" to "business",
        "knowlege" to "knowledge",
        "knowladge" to "knowledge",
        "langauge" to "language",
        "languge" to "language",
        "untill" to "until",
        "begining" to "beginning",
        "tommorow" to "tomorrow",
        "tomorow" to "tomorrow",
        "tomorro" to "tomorrow",
        "yesterdy" to "yesterday",
        "neccessary" to "necessary",
        "necesary" to "necessary",
        "necessery" to "necessary",
        "recommmend" to "recommend",
        "recomend" to "recommend",
        "reccomend" to "recommend",
        "recomendation" to "recommendation",
        "bureacracy" to "bureaucracy",
        "burocracy" to "bureaucracy",
        "parliment" to "parliament",
        "commitee" to "committee",
        "comittee" to "committee",
        "committe" to "committee",
        "millenium" to "millennium",
        "milennium" to "millennium",
        "acheive" to "achieve",
        "acheivement" to "achievement",
        "arguement" to "argument",
        "calender" to "calendar",
        "catagory" to "category",
        "concious" to "conscious",
        "consistant" to "consistent",
        "critisize" to "criticize",
        "curiousity" to "curiosity",
        "decieve" to "deceive",
        "desparate" to "desperate",
        "diffrent" to "different",
        "diferent" to "different",
        "disapoint" to "disappoint",
        "dissapoint" to "disappoint",
        "disapointed" to "disappointed",
        "exagerate" to "exaggerate",
        "existance" to "existence",
        "experiance" to "experience",
        "familar" to "familiar",
        "finaly" to "finally",
        "foriegn" to "foreign",
        "fourty" to "forty",
        "foward" to "forward",
        "grammer" to "grammar",
        "gratefull" to "grateful",
        "gaurd" to "guard",
        "happend" to "happened",
        "hapened" to "happened",
        "harrass" to "harass",
        "immediatly" to "immediately",
        "imediatly" to "immediately",
        "independant" to "independent",
        "intrest" to "interest",
        "intersting" to "interesting",
        "interupt" to "interrupt",
        "libary" to "library",
        "lisence" to "license",
        "maintainance" to "maintenance",
        "mispell" to "misspell",
        "noticable" to "noticeable",
        "occassion" to "occasion",
        "persistant" to "persistent",
        "posession" to "possession",
        "prefered" to "preferred",
        "priviledge" to "privilege",
        "probaly" to "probably",
        "probabaly" to "probably",
        "pronounciation" to "pronunciation",
        "realy" to "really",
        "relly" to "really",
        "refered" to "referred",
        "relevent" to "relevant",
        "religous" to "religious",
        "remeber" to "remember",
        "rember" to "remember",
        "rythm" to "rhythm",
        "scedule" to "schedule",
        "shedule" to "schedule",
        "sieze" to "seize",
        "similiar" to "similar",
        "sincerly" to "sincerely",
        "speach" to "speech",
        "succesful" to "successful",
        "sucessful" to "successful",
        "sucess" to "success",
        "suprise" to "surprise",
        "surprize" to "surprise",
        "tatoo" to "tattoo",
        "therefor" to "therefore",
        "truely" to "truly",
        "unfortunatly" to "unfortunately",
        "usefull" to "useful",
        "vaccuum" to "vacuum",
        "wether" to "whether",
        "wierd" to "weird",
        "writting" to "writing",
        "writen" to "written",
        "alot" to "a lot",
        "thankyou" to "thank you",
        "goodmorning" to "good morning",
        "goodnight" to "good night",
        "incase" to "in case",
        "aswell" to "as well",
        "atleast" to "at least",
        "eachother" to "each other",
        "backbutton" to "back button",
        "responsve" to "responsive",
        "rrsonsive" to "responsive",
        "optimzed" to "optimized",
        "optmized" to "optimized",
        "menchanucs" to "mechanics",
        "mechanucs" to "mechanics",
        "mechnics" to "mechanics",
        "rippple" to "ripple",
        "riple" to "ripple",
        "thier" to "their",
        "wrod" to "word",
        "frim" to "from",
        "tge" to "the",
        "anf" to "and",
        "yoy" to "you",
        "hrllo" to "hello",
        "gppd" to "good",
        "plase" to "please",
        "langugae" to "language",
        "autocrrect" to "autocorrect",
        "autocorect" to "autocorrect",
        "autocoreect" to "autocorrect",
        "tht" to "that",
        "yime" to "time",
        "tyme" to "time",
        "tme" to "time",
        "wht" to "what",
        "whn" to "when",
        "whr" to "where",
        "frm" to "from",
        "wrk" to "work",
        "snd" to "send",
        "fnd" to "find",
        "lke" to "like",
        "mke" to "make",
        "tke" to "take",
        "gve" to "give",
        "hve" to "have",
        "hv" to "have",
        "bck" to "back",
        "sry" to "sorry",
        "tmrw" to "tomorrow",
        "tday" to "today",
        "jst" to "just",
        "dnt" to "don't",
        "cnt" to "can't",
        "wnt" to "want",
        "shld" to "should",
        "wld" to "would",
        "cld" to "could",
        "shud" to "should",
        "wud" to "would",
        "cud" to "could",
        "thnk" to "think",
        "thnks" to "thanks",
        "gammar" to "grammar",
        "sentneces" to "sentences",
        "rly" to "really",
        "bcz" to "because",
        "bcoz" to "because",
        "bcos" to "because",
        "ppl" to "people",
        "msg" to "message",
        "abt" to "about",
        "knw" to "know",
        "kno" to "know",
        "yr" to "your",
        "nd" to "and",
        "fo" to "of",
        "yhr" to "the",
        "nigt" to "night",
        "hpy" to "happy",
        "froty" to "frosty",
        "glosy" to "glossy",
        "razr" to "razor",
        "dont" to "don't",
        "didnt" to "didn't",
        "doesnt" to "doesn't",
        "isnt" to "isn't",
        "arent" to "aren't",
        "wasnt" to "wasn't",
        "werent" to "weren't",
        "havent" to "haven't",
        "hasnt" to "hasn't",
        "hadnt" to "hadn't",
        "wouldnt" to "wouldn't",
        "couldnt" to "couldn't",
        "shouldnt" to "shouldn't",
        "youre" to "you're",
        "theyre" to "they're",
        "thats" to "that's",
        "whats" to "what's",
        "wheres" to "where's",
        "theres" to "there's",
        "heres" to "here's",
        "im" to "I'm",
        "ive" to "I've",
        "youve" to "you've",
        "weve" to "we've",
        "theyve" to "they've",
        "youll" to "you'll",
        "theyll" to "they'll",
        "i" to "I"
    )

    val orderedWords: List<String> by lazy {
        val seen = LinkedHashSet<String>(3600)
        fun appendRaw(block: String) {
            val sb = StringBuilder()
            for (ch in block) {
                if (ch.isWhitespace()) {
                    if (sb.isNotEmpty()) {
                        seen.add(sb.toString().lowercase())
                        sb.setLength(0)
                    }
                } else {
                    sb.append(ch)
                }
            }
            if (sb.isNotEmpty()) seen.add(sb.toString().lowercase())
        }
        appendRaw(rawTier1Core)
        appendRaw(rawOxfordAZ)
        seen.addAll(EnglishVerbForms.allForms)
        seen.toList()
    }
}
