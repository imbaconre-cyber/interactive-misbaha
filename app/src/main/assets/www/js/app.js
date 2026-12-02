/* Misbaha App - Interactive 3D Misbaha & Customizable Dhikr Counter */
(() => {
  'use strict';

  const DEFAULT_DHIKRS = [
    { id: 'd1', text: 'سُبْحَانَ اللَّهِ', count: '100', countValue: 100, virtue: 'يُكْتَبُ لَهُ أَلْفُ حَسَنَةٍ أَوْ يُحَطَّ عَنْهُ أَلْفُ خَطِيئَةٍ.', translit: 'Subhan Allah', translation: 'Glory be to Allah.' },
    { id: 'd2', text: 'اللَّهُ أَكْبَرُ', count: '100', countValue: 100, virtue: 'مَنْ قَالَ اللَّهُ أَكْبَرُ كُتِبَتْ لَهُ عِشْرُونَ حَسَنَةً وَحُطَّتْ عَنْهُ عِشْرُونَ سَيِّئَةً. اللَّهُ أَكْبَرُ مِنْ كُلِّ شَيْءٍ.', translit: 'Allahu Akbar', translation: 'Allah is the Greatest.' },
    { id: 'd3', text: 'أَسْتَغْفِرُ اللَّهَ', count: '100', countValue: 100, virtue: 'لِفِعْلِ الرَّسُولِ صَلَّى اللَّهُ عَلَيْهِ وَسَلَّمَ.', translit: 'Astaghfirullah', translation: 'I seek forgiveness from Allah.' },
    { id: 'd4', text: 'لَا إِلَهَ إِلَّا اللَّهُ', count: '100', countValue: 100, virtue: 'أَفْضَلُ الذِّكْرِ لَا إِلَهَ إِلَّا اللَّهُ.', translit: 'La ilaha illallah', translation: 'There is no deity except Allah.' },
    { id: 'd5', text: 'سُبْحَانَ اللَّهِ وَبِحَمْدِهِ', count: '100', countValue: 100, virtue: 'مَنْ قَالَهَا مِائَةَ مَرَّةٍ فِي يَوْمٍ حُطَّتْ خَطَايَاهُ وَإِنْ كَانَتْ مِثْلَ زَبَدِ الْبَحْرِ. وَمَنْ قَالَهَا مِائَةَ مَرَّةٍ حِينَ يُصْبِحُ وَحِينَ يُمْسِي لَمْ يَأْتِ أَحَدٌ يَوْمَ الْقِيَامَةِ بِأَفْضَلَ مِمَّا جَاءَ بِهِ إِلَّا أَحَدٌ قَالَ مِثْلَ مَا قَالَ أَوْ زَادَ عَلَيْهِ.', translit: 'Subhan Allahi wa bihamdihi', translation: 'Glory and praise be to Allah.' },
    { id: 'd6', text: 'الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ', count: '100', countValue: 100, virtue: 'تَمْلَأُ مِيزَانَ الْعَبْدِ بِالْحَسَنَاتِ.', translit: 'Alhamdu lillahi rabbil alamin', translation: 'All praise is due to Allah, Lord of the worlds.' },
    { id: 'd7', text: 'سُبْحَانَ اللَّهِ وَالْحَمْدُ لِلَّهِ', count: '100', countValue: 100, virtue: 'تَمْلَانِ مَا بَيْنَ السَّمَاوَاتِ وَالْأَرْضِ.', translit: 'Subhan Allah walhamdulillah', translation: 'Glory be to Allah and all praise is due to Allah.' },
    { id: 'd8', text: 'لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ', count: 'أي عدد', countValue: 0, virtue: 'كَنْزٌ مِنْ كُنُوزِ الْجَنَّةِ (أَيُّ عَدَدٍ).', translit: 'La hawla wa la quwwata illa billah', translation: 'There is no power nor strength except through Allah.' },
    { id: 'd9', text: 'سُبْحَانَ اللَّهِ الْعَظِيمِ وَبِحَمْدِهِ', count: 'أي عدد', countValue: 0, virtue: 'غُرِسَتْ لَهُ نَخْلَةٌ فِي الْجَنَّةِ (أَيُّ عَدَدٍ).', translit: 'Subhan Allahil azeem wa bihamdihi', translation: 'Glory be to Allah, the Magnificent, and praise be to Him.' },
    { id: 'd10', text: 'اللَّهُمَّ صَلِّ وَسَلِّمْ وَبَارِكْ عَلَى سَيِّدِنَا مُحَمَّدٍ', count: 'أي عدد', countValue: 0, virtue: 'مَنْ صَلَّى عَلَى النَّبِيِّ ﷺ مَرَّةً صَلَّى اللَّهُ عَلَيْهِ بِهَا عَشْرًا.', translit: 'Allahumma salli wa sallim wa barik ala sayyidina Muhammad', translation: 'O Allah, send prayers, peace, and blessings upon our master Muhammad.' },
    { id: 'd11', text: 'سُبْحَانَ اللَّهِ وَبِحَمْدِهِ ، سُبْحَانَ اللَّهِ الْعَظِيمِ', count: 'أي عدد', countValue: 0, virtue: 'ثَقِيلَتَانِ فِي الْمِيزَانِ حَبِيبَتَانِ إِلَى الرَّحْمَنِ (أَيُّ عَدَدٍ).', translit: 'Subhan Allahi wa bihamdihi, Subhan Allahil azeem', translation: 'Two phrases light on the tongue, heavy on the scales, beloved to the Most Merciful.' },
    { id: 'd12', text: 'الْحَمْدُ لِلَّهِ حَمْدًا كَثِيرًا طَيِّبًا مُبَارَكًا فِيهِ.', count: 'أي عدد', countValue: 0, virtue: 'قَالَ النَّبِيُّ صَلَّى اللَّهُ عَلَيْهِ وَسَلَّمَ: "لَقَدْ رَأَيْتُ اثْنَى عَشَرَ مَلَكًا يَبْتَدِرُونَهَا، أَيُّهُمْ يَرْفَعُهَا".', translit: 'Alhamdu lillahi hamdan kathiran tayyiban mubarakan fih', translation: 'Praise be to Allah, abundant, good, and blessed praise.' },
    { id: 'd13', text: 'سُبْحَانَ اللَّهِ، وَالْحَمْدُ لِلَّهِ، وَلَا إِلَهَ إِلَّا اللَّهُ، وَاللَّهُ أَكْبَرُ', count: 'أي عدد', countValue: 0, virtue: 'أَنَّهُنَّ أَحَبُّ الْكَلَامِ إِلَى اللَّهِ، وَمُكَفِّرَاتُ لِلذُّنُوبِ، وَغَرْسُ الْجَنَّةِ، وَجُنَّةٌ لِقَابِلِهِنَّ مِنَ النَّارِ، وَأَحَبُّ إِلَى النَّبِيِّ عَلَيْهِ السَّلَامُ مِمَّا طَلَعَتْ عَلَيْهِ الشَّمْسُ، وَالْبَاقِيَاتُ الصَّالِحَاتُ.', translit: 'Subhan Allah, walhamdulillah, wa la ilaha illallah, wallahu akbar', translation: 'The most beloved words to Allah; they expiate sins and are treasures of Paradise.' },
    { id: 'd14', text: 'اللَّهُ أَكْبَرُ كَبِيرًا ، وَالْحَمْدُ لِلَّهِ كَثِيرًا ، وَسُبْحَانَ اللَّهِ بُكْرَةً وَأَصِيلًا.', count: 'أي عدد', countValue: 0, virtue: 'قَالَ النَّبِيُّ صَلَّى اللَّهُ عَلَيْهِ وَسَلَّمَ: "عَجِبْتُ لَهَا ، فُتِحَتْ لَهَا أَبْوَابُ السَّمَاءِ".', translit: 'Allahu akbar kabira, walhamdulillahi kathira, wa subhan Allahi bukratan wa asila', translation: 'Allah is Most Great; abundant praise and glory be to Allah morning and evening.' },
    { id: 'd15', text: 'لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ.', count: '100', countValue: 100, virtue: 'مَنْ قَالَهَا مِائَةَ مَرَّةٍ فِي يَوْمٍ كَانَتْ لَهُ عَدْلَ عَشْرِ رِقَابٍ، وَكُتِبَتْ لَهُ مِئَةُ حَسَنَةٍ، وَمُحِيَتْ عَنْهُ مِئَةُ سَيِّئَةٍ، وَكَانَتْ لَهُ حِرْزًا مِنَ الشَّيْطَانِ يَوْمَهُ ذَلِكَ حَتَّى يُمْسِيَ.', translit: 'La ilaha illallahu wahdahu la sharika lah...', translation: 'None has the right to be worshipped but Allah alone, with no partner.' },
    { id: 'd16', text: 'سُبْحَانَ اللهِ، وَالْحَمْدُ لِلَّهِ ، وَلَا إِلَهَ إِلَّا اللَّهُ، وَاللَّهُ أَكْبَرُ، وَلَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ.', count: 'أي عدد', countValue: 0, virtue: 'هَذِهِ الْكَلِمَاتُ مِنَ الْبَاقِيَاتِ الصَّالِحَاتِ، وَقَوْلُ "لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ" كَنْزٌ مِنْ كُنُوزِ الْجَنَّةِ.', translit: 'Subhan Allah, walhamdulillah, wa la ilaha illallah, wallahu akbar, wa la hawla wa la quwwata illa billah', translation: 'These are among the enduring good deeds.' },
    { id: 'd17', text: 'سُبْحَانَ اللَّهِ ، وَالْحَمْدُ لِلَّهِ ، وَلَا إِلَهَ إِلَّا اللَّهُ ، وَاللَّهُ أَكْبَرُ ، اللَّهُمَّ اغْفِرْ لِي ، اللَّهُمَّ ارْحَمْنِي ، اللَّهُمَّ ارْزُقْنِي.', count: 'أي عدد', countValue: 0, virtue: 'خَيْرُ الدُّنْيَا وَالْآخِرَةِ.', translit: 'Subhan Allah, walhamdulillah, wa la ilaha illallah, wallahu akbar, Allahumma-ghfir li, Allahumma-rhamni, Allahumma-rzuqni', translation: 'Goodness of this world and the Hereafter.' },
    { id: 'd18', text: 'اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ وَعَلَى آلِ مُحَمَّدٍ كَمَا صَلَّيْتَ عَلَى إِبْرَاهِيمَ, وَعَلَى آلِ إِبْرَاهِيمَ إِنَّكَ حَمِيدٌ مَجِيدٌ اللَّهُمَّ بَارِكْ عَلَى مُحَمَّدٍ وَعَلَى آلِ مُحَمَّدٍ كَمَا بَارَكْتَ عَلَى إِبْرَاهِيمَ وَعَلَى آلِ إِبْرَاهِيمَ إِنَّكَ حَمِيدٌ مَجِيدٌ.', count: 'أي عدد', countValue: 0, virtue: 'فِي كُلِّ مَرَّةٍ تُحَطُّ عَنْهُ عَشْرُ خَطَايَا وَيُرْفَعُ لَهُ عَشْرُ دَرَجَاتٍ وَيُصَلِّي اللَّهُ عَلَيْهِ عَشْرًا وَتُعْرَضُ عَلَى الرَّسُولِ صَلَّى اللَّهُ عَلَيْهِ وَسَلَّمَ (أَيُّ عَدَدٍ).', translit: 'Allahumma salli ala Muhammad...', translation: 'The complete Salat Ibrahimiyyah.' },
    { id: 'd19', text: 'أَسْتَغْفِرُ اللَّهَ وَأَتُوبُ إِلَيْهِ', count: '70+', countValue: 70, virtue: 'كَانَ النَّبِيُّ اللَّهِ يَسْتَغْفِرُ اللَّهَ وَيَتُوبُ إِلَيْهِ أَكْثَرَ مِنْ سَبْعِينَ مَرَّةً فِي الْيَوْمِ. (الْبُخَارِيُّ 6307)', translit: 'Astaghfirullaha wa atubu ilayh', translation: 'I seek Allah’s forgiveness and repent to Him.' }
  ];

  const I18N = {
    ar: { appName:'المسبحة', currentDhikr:'الذكر الحالي', repetitions:'عدد المرات', virtue:'الفضل', of:'من', reset:'إعادة', count:'تسبيح', auto:'تلقائي', pause:'إيقاف', settings:'الإعدادات', background:'الخلفية', uploadBg:'رفع صورة خلفية', material:'مادة المسبحة', beadColor:'لون الحبة', accentColor:'لون الزخرفة', tasselColor:'لون الشُرّابة', counterSettings:'إعدادات العداد', target:'الهدف', showVirtue:'إظهار الفضل', showRepetition:'إظهار عدد المرات', sound:'الصوت', vibration:'الاهتزاز', autoSpeed:'سرعة التسبيح التلقائي', fast:'سريع', slow:'بطيء', language:'اللغة', showTranslit:'إظهار النطق/الترجمة', dhikrManager:'إدارة الأذكار', addDhikr:'إضافة ذكر', dhikrList:'قائمة الأذكار', dhikrText:'نص الذكر', cancel:'إلغاء', delete:'حذف', save:'حفظ', completionSub:'أتممت دورة التسبيح', continue:'متابعة', any:'أي عدد', dhikrDefault:'افتراضي الذكر', custom:'مخصص', edit:'تعديل', confirmReset:'إعادة العداد إلى الصفر؟' },
    en: { appName:'Misbaha', currentDhikr:'Current Dhikr', repetitions:'Repetitions', virtue:'Virtue', of:'of', reset:'Reset', count:'Count', auto:'Auto', pause:'Pause', settings:'Settings', background:'Background', uploadBg:'Upload background image', material:'Misbaha Material', beadColor:'Bead color', accentColor:'Accent color', tasselColor:'Tassel color', counterSettings:'Counter Settings', target:'Target', showVirtue:'Show virtue', showRepetition:'Show repetition count', sound:'Sound', vibration:'Vibration', autoSpeed:'Auto-tasbih speed', fast:'Fast', slow:'Slow', language:'Language', showTranslit:'Show transliteration/translation', dhikrManager:'Dhikr Manager', addDhikr:'Add Dhikr', dhikrList:'Dhikr List', dhikrText:'Dhikr text', cancel:'Cancel', delete:'Delete', save:'Save', completionSub:'You completed a tasbih cycle', continue:'Continue', any:'Any number', dhikrDefault:'Dhikr default', custom:'Custom', edit:'Edit', confirmReset:'Reset counter to zero?' },
    fr: { appName:'Misbaha', currentDhikr:'Dhikr actuel', repetitions:'Répétitions', virtue:'Mérite', of:'sur', reset:'Réinit.', count:'Compter', auto:'Auto', pause:'Pause', settings:'Paramètres', background:'Arrière-plan', uploadBg:'Télécharger une image', material:'Matière du misbaha', beadColor:'Couleur des perles', accentColor:'Couleur accent', tasselColor:'Couleur pompon', counterSettings:'Paramètres du compteur', target:'Objectif', showVirtue:'Afficher le mérite', showRepetition:'Afficher le nombre', sound:'Son', vibration:'Vibration', autoSpeed:'Vitesse auto', fast:'Rapide', slow:'Lent', language:'Langue', showTranslit:'Afficher translittération/traduction', dhikrManager:'Gestion des dhikrs', addDhikr:'Ajouter un dhikr', dhikrList:'Liste des dhikrs', dhikrText:'Texte du dhikr', cancel:'Annuler', delete:'Supprimer', save:'Enregistrer', completionSub:'Vous avez terminé un cycle', continue:'Continuer', any:'Nombre libre', dhikrDefault:'Par défaut du dhikr', custom:'Personnalisé', edit:'Modifier', confirmReset:'Remettre le compteur à zéro ?' }
  };

  const BACKGROUNDS = [
    { id:'arabesque-a', name:{ar:'أرابيسك زمردي',en:'Emerald Arabesque',fr:'Arabesque émeraude'}, class:'arabesque-a' },
    { id:'arabesque-b', name:{ar:'أرابيسك ملكي',en:'Royal Arabesque',fr:'Arabesque royal'}, class:'arabesque-b' },
    { id:'arabesque-c', name:{ar:'سماء مدارية',en:'Orbital Sky',fr:'Ciel orbital'}, class:'arabesque-c' },
    { id:'solid', name:{ar:'داكن ثابت',en:'Solid Dark',fr:'Sombre uni'}, class:'solid' },
    { id:'custom', name:{ar:'صورة مخصصة',en:'Custom Image',fr:'Image personnalisée'}, class:'custom' }
  ];

  const MATERIALS = [
    { id:'sandalwood', name:{ar:'خشب الصندل',en:'Sandalwood',fr:'Bois de santal'}, bead:'#b8895a', accent:'#ecd2a0', tassel:'#b8895a', type:'wood' },
    { id:'walnut', name:{ar:'خشب الجوز',en:'Walnut',fr:'Noyer'}, bead:'#6b4a2f', accent:'#c89b6d', tassel:'#6b4a2f', type:'wood' },
    { id:'ebony', name:{ar:'خشب الأبنوس',en:'Ebony',fr:'Ébène'}, bead:'#2b211d', accent:'#bfa074', tassel:'#2b211d', type:'wood' },
    { id:'carnelian', name:{ar:'عقيق أحمر',en:'Carnelian Agate',fr:'Cornaline'}, bead:'#a63b2b', accent:'#f0c27a', tassel:'#8e2d20', type:'agate' },
    { id:'emerald', name:{ar:'عقيق زمردي',en:'Emerald Agate',fr:'Agate émeraude'}, bead:'#1f7a5a', accent:'#d6c07a', tassel:'#1a6248', type:'agate' },
    { id:'sapphire', name:{ar:'عقيق أزرق',en:'Royal Agate',fr:'Agate royale'}, bead:'#245b9e', accent:'#d9c27b', tassel:'#1d487d', type:'agate' },
    { id:'onyx', name:{ar:'عقيق أسود',en:'Onyx',fr:'Onyx'}, bead:'#22262d', accent:'#d4a853', tassel:'#22262d', type:'agate' },
    { id:'gold', name:{ar:'ذهب مصقول',en:'Brushed Gold',fr:'Or brossé'}, bead:'#c99a2e', accent:'#ffe7a3', tassel:'#b8860b', type:'metal' },
    { id:'silver', name:{ar:'فضة',en:'Silver',fr:'Argent'}, bead:'#9da7b3', accent:'#f0f3f7', tassel:'#8893a0', type:'metal' },
    { id:'bronze', name:{ar:'برونز',en:'Bronze',fr:'Bronze'}, bead:'#916b45', accent:'#e0b07a', tassel:'#7a5635', type:'metal' },
    { id:'titanium', name:{ar:'تيتانيوم داكن',en:'Dark Titanium',fr:'Titane foncé'}, bead:'#4a5563', accent:'#93c5fd', tassel:'#374151', type:'metal' }
  ];

  const STORAGE_KEY = 'misbaha_app_v1';
  const $ = (s) => document.querySelector(s);
  const $$ = (s) => Array.from(document.querySelectorAll(s));

  const state = loadState();
  let autoTimer = null;
  let audioCtx = null;
  let editingDhikrId = null;
  let canvas, ctx, W=0, H=0, DPR=1;
  let beadOffset = 0; // continuous offset in bead units
  let animFrame = null;
  let lastTime = 0;

  function uid() { return 'id_' + Math.random().toString(36).slice(2, 10); }

  function defaultState() {
    return {
      lang: 'ar',
      showTranslit: false,
      showVirtue: true,
      showRepetition: true,
      sound: false,
      vibration: true,
      background: 'arabesque-a',
      solidBg: '#0a0f14',
      customBg: '',
      material: 'gold',
      beadColor: '#c99a2e',
      accentColor: '#ffe7a3',
      tasselColor: '#b8860b',
      targetMode: 'dhikr', // dhikr|33|99|100|custom
      customTarget: 100,
      speedMs: 700,
      activeDhikrId: 'd1',
      count: 0,
      dhikrs: JSON.parse(JSON.stringify(DEFAULT_DHIKRS))
    };
  }

  function loadState() {
    try {
      const raw = localStorage.getItem(STORAGE_KEY);
      if (!raw) return defaultState();
      const parsed = JSON.parse(raw);
      const base = defaultState();
      // merge shallow, ensure dhikrs
      const merged = { ...base, ...parsed };
      if (!Array.isArray(merged.dhikrs) || !merged.dhikrs.length) merged.dhikrs = base.dhikrs;
      // ensure default dhikrs exist? keep user's list as-is but ensure active exists
      if (!merged.dhikrs.find(d => d.id === merged.activeDhikrId)) merged.activeDhikrId = merged.dhikrs[0].id;
      return merged;
    } catch { return defaultState(); }
  }

  function saveState() {
    try { localStorage.setItem(STORAGE_KEY, JSON.stringify(state)); } catch {}
  }

  function t(key) { return (I18N[state.lang] && I18N[state.lang][key]) || I18N.en[key] || key; }

  function activeDhikr() { return state.dhikrs.find(d => d.id === state.activeDhikrId) || state.dhikrs[0]; }

  function getTarget() {
    const d = activeDhikr();
    if (state.targetMode === 'dhikr') return d.countValue > 0 ? d.countValue : 100;
    if (state.targetMode === 'custom') return Math.max(1, parseInt(state.customTarget, 10) || 100);
    const n = parseInt(state.targetMode, 10);
    return Number.isFinite(n) && n > 0 ? n : 100;
  }

  function applyI18n() {
    document.documentElement.lang = state.lang;
    document.documentElement.dir = state.lang === 'ar' ? 'rtl' : 'ltr';
    $$('[data-i18n]').forEach(el => {
      const k = el.getAttribute('data-i18n');
      if (k === 'auto') el.textContent = autoTimer ? t('pause') : t('auto');
      else el.textContent = t(k);
    });
    $('#target-select').options[0].textContent = t('dhikrDefault');
    $('#target-select').options[4].textContent = t('custom');
    // speed preset labels
    const chips = $$('#speed-presets .chip');
    if (chips[0]) chips[0].textContent = t('slow');
    if (chips[1]) chips[1].textContent = state.lang === 'ar' ? 'متوسط' : state.lang === 'fr' ? 'Moyen' : 'Medium';
    if (chips[2]) chips[2].textContent = t('fast');
    renderDhikrList();
    renderDhikrManager();
    renderBackgroundOptions();
    renderMaterialOptions();
  }

  function renderDhikrSection() {
    const d = activeDhikr();
    const target = getTarget();
    $('#dhikr-text').textContent = d.text;
    const showExtra = state.showTranslit;
    $('#dhikr-translit').textContent = showExtra && d.translit ? d.translit : '';
    $('#dhikr-translit').style.display = showExtra && d.translit ? '' : 'none';
    $('#dhikr-translation').textContent = showExtra && d.translation ? d.translation : '';
    $('#dhikr-translation').style.display = showExtra && d.translation ? '' : 'none';
    $('#repetition-badge').style.display = state.showRepetition ? '' : 'none';
    $('#repetition-value').textContent = d.count || (d.countValue ? String(d.countValue) : t('any'));
    $('#virtue-toggle').style.display = state.showVirtue ? '' : 'none';
    $('#virtue-card').classList.toggle('open', state.showVirtue && $('#virtue-card').dataset.open === '1');
    $('#virtue-text').textContent = d.virtue || '';
    if (!state.showVirtue) $('#virtue-card').classList.remove('open');
    $('#target-value').textContent = target;
    updateCounterUI();
  }

  function updateCounterUI() {
    const target = getTarget();
    const count = Math.min(state.count, target);
    $('#count-value').textContent = count;
    $('#target-value').textContent = target;
    const pct = target > 0 ? Math.round((count / target) * 100) : 0;
    $('#count-percent').textContent = pct + '%';
    const circumference = 2 * Math.PI * 96;
    const offset = circumference - (Math.min(count / target, 1) * circumference);
    $('#ring-fg').style.strokeDasharray = String(circumference);
    $('#ring-fg').style.strokeDashoffset = String(offset);
  }

  function setActiveDhikr(id, reset = true) {
    state.activeDhikrId = id;
    if (reset) { state.count = 0; beadOffset = 0; }
    stopAuto();
    saveState();
    renderDhikrSection();
    renderDhikrList();
    renderDhikrManager();
  }

  function increment(source = 'manual') {
    const target = getTarget();
    if (state.count >= target) {
      completeCycle();
      return;
    }
    state.count += 1;
    beadOffset += 1;
    showFeedback();
    feedbackEffects();
    updateCounterUI();
    saveState();
    if (state.count >= target) {
      setTimeout(completeCycle, 250);
    }
  }

  function completeCycle() {
    stopAuto();
    $('#completion-overlay').classList.add('open');
    feedbackEffects(true);
  }

  function resetCounter(confirmAsk = false) {
    if (confirmAsk && state.count > 0 && !window.confirm(t('confirmReset'))) return;
    state.count = 0;
    beadOffset = 0;
    stopAuto();
    saveState();
    updateCounterUI();
  }

  function showFeedback() {
    const el = $('#bead-feedback');
    el.classList.remove('show');
    // force reflow
    void el.offsetWidth;
    el.classList.add('show');
  }

  function feedbackEffects(strong = false) {
    if (state.sound) playClick(strong);
    if (state.vibration && navigator.vibrate) navigator.vibrate(strong ? [30, 40, 60] : 18);
  }

  function playClick(strong=false) {
    try {
      const Ctx = window.AudioContext || window.webkitAudioContext;
      if (!Ctx) return;
      if (!audioCtx) audioCtx = new Ctx();
      if (audioCtx.state === 'suspended') audioCtx.resume();
      const o = audioCtx.createOscillator();
      const g = audioCtx.createGain();
      o.type = 'sine';
      o.frequency.value = strong ? 660 : 880;
      g.gain.setValueAtTime(0.0001, audioCtx.currentTime);
      g.gain.exponentialRampToValueAtTime(strong ? 0.08 : 0.04, audioCtx.currentTime + 0.01);
      g.gain.exponentialRampToValueAtTime(0.0001, audioCtx.currentTime + (strong ? 0.18 : 0.08));
      o.connect(g); g.connect(audioCtx.destination);
      o.start(); o.stop(audioCtx.currentTime + (strong ? 0.2 : 0.1));
    } catch {}
  }

  function startAuto() {
    if (autoTimer) return;
    autoTimer = setInterval(() => {
      const target = getTarget();
      if (state.count >= target) { completeCycle(); return; }
      increment('auto');
    }, state.speedMs);
    $('#icon-play').style.display = 'none';
    $('#icon-pause').style.display = '';
    $('#auto-label').textContent = t('pause');
  }

  function stopAuto() {
    if (autoTimer) { clearInterval(autoTimer); autoTimer = null; }
    $('#icon-play').style.display = '';
    $('#icon-pause').style.display = 'none';
    $('#auto-label').textContent = t('auto');
  }

  function toggleAuto() { autoTimer ? stopAuto() : startAuto(); }
  // ---------- Canvas / Misbaha ----------
  function setupCanvas() {
    canvas = $('#misbaha-canvas');
    ctx = canvas.getContext('2d');
    resizeCanvas();
    window.addEventListener('resize', resizeCanvas, { passive: true });
  }

  function resizeCanvas() {
    const rect = canvas.getBoundingClientRect();
    DPR = Math.min(window.devicePixelRatio || 1, 2);
    W = Math.floor(rect.width * DPR);
    H = Math.floor(rect.height * DPR);
    if (canvas.width !== W || canvas.height !== H) {
      canvas.width = W; canvas.height = H;
    }
  }

  function beadType(index1) {
    if (index1 === 100) return 'imam';
    if (index1 === 30 || index1 === 60 || index1 === 90) return 'marker';
    return 'normal';
  }

  function getBeadColors() {
    return { main: state.beadColor, accent: state.accentColor, tassel: state.tasselColor };
  }

  function shade(hex, amt) {
    try {
      const c = hex.replace('#','');
      const num = parseInt(c.length===3 ? c.split('').map(x=>x+x).join('') : c, 16);
      let r = (num>>16)+amt, g = ((num>>8)&0xff)+amt, b = (num&0xff)+amt;
      r=Math.max(0,Math.min(255,r)); g=Math.max(0,Math.min(255,g)); b=Math.max(0,Math.min(255,b));
      return '#' + ((1<<24)+(r<<16)+(g<<8)+b).toString(16).slice(1);
    } catch { return hex; }
  }

  function drawBead(x, y, r, type, angle, colors, alpha=1) {
    ctx.save();
    ctx.globalAlpha = alpha;
    ctx.translate(x, y);
    ctx.rotate(angle);

    // shadow
    ctx.beginPath();
    ctx.ellipse(2, r*0.35, r*0.95, r*0.45, 0, 0, Math.PI*2);
    ctx.fillStyle = 'rgba(0,0,0,0.25)';
    ctx.fill();

    const main = colors.main;
    const accent = colors.accent;
    let grad;
    if (type === 'imam') {
      // elongated imam bead
      const w = r * 0.95, h = r * 1.7;
      grad = ctx.createLinearGradient(-w, -h, w, h);
      grad.addColorStop(0, shade(main, 60));
      grad.addColorStop(0.35, main);
      grad.addColorStop(0.7, shade(main, -35));
      grad.addColorStop(1, shade(main, -60));
      roundRectPath(-w, -h, w*2, h*2, w*0.85);
      ctx.fillStyle = grad; ctx.fill();
      ctx.strokeStyle = shade(accent, 10); ctx.lineWidth = Math.max(1, r*0.12);
      ctx.stroke();
      // decorative collar
      ctx.fillStyle = accent;
      ctx.fillRect(-w*0.9, -h*0.45, w*1.8, r*0.18);
      ctx.fillRect(-w*0.9, h*0.25, w*1.8, r*0.18);
      // tassel
      ctx.strokeStyle = colors.tassel;
      ctx.lineWidth = Math.max(1.5, r*0.12);
      ctx.beginPath(); ctx.moveTo(0, h); ctx.lineTo(0, h + r*1.2); ctx.stroke();
      for (let i=-2;i<=2;i++) {
        ctx.beginPath();
        ctx.moveTo(0, h + r*0.9);
        ctx.quadraticCurveTo(i*r*0.25, h + r*1.5, i*r*0.35, h + r*1.9);
        ctx.strokeStyle = shade(colors.tassel, i*8);
        ctx.lineWidth = Math.max(1, r*0.08);
        ctx.stroke();
      }
      // highlight
      ctx.beginPath();
      ctx.ellipse(-w*0.25, -h*0.35, w*0.22, h*0.35, -0.2, 0, Math.PI*2);
      ctx.fillStyle = 'rgba(255,255,255,0.18)';
      ctx.fill();
    } else if (type === 'marker') {
      // larger faceted/disc marker bead
      const sides = 8;
      const rr = r * 1.28;
      grad = ctx.createRadialGradient(-rr*0.3, -rr*0.35, rr*0.2, 0, 0, rr*1.2);
      grad.addColorStop(0, shade(main, 70));
      grad.addColorStop(0.4, main);
      grad.addColorStop(1, shade(main, -50));
      ctx.beginPath();
      for (let i=0;i<sides;i++) {
        const a = (i/sides)*Math.PI*2 - Math.PI/2;
        const px = Math.cos(a)*rr, py = Math.sin(a)*rr*0.85;
        i===0 ? ctx.moveTo(px,py) : ctx.lineTo(px,py);
      }
      ctx.closePath();
      ctx.fillStyle = grad; ctx.fill();
      ctx.strokeStyle = accent; ctx.lineWidth = Math.max(1.5, r*0.14);
      ctx.stroke();
      // inner facet
      ctx.beginPath();
      for (let i=0;i<sides;i++) {
        const a = (i/sides)*Math.PI*2 - Math.PI/2;
        const px = Math.cos(a)*rr*0.55, py = Math.sin(a)*rr*0.48;
        i===0 ? ctx.moveTo(px,py) : ctx.lineTo(px,py);
      }
      ctx.closePath();
      ctx.strokeStyle = 'rgba(255,255,255,0.2)'; ctx.lineWidth = 1; ctx.stroke();
    } else {
      // normal spherical bead
      grad = ctx.createRadialGradient(-r*0.35, -r*0.35, r*0.15, 0, 0, r);
      grad.addColorStop(0, shade(main, 75));
      grad.addColorStop(0.45, main);
      grad.addColorStop(1, shade(main, -55));
      ctx.beginPath();
      ctx.arc(0, 0, r, 0, Math.PI*2);
      ctx.fillStyle = grad; ctx.fill();
      ctx.strokeStyle = 'rgba(255,255,255,0.08)';
      ctx.lineWidth = 1; ctx.stroke();
    }
    ctx.restore();
  }

  function roundRectPath(x,y,w,h,r) {
    ctx.beginPath();
    ctx.moveTo(x+r,y);
    ctx.arcTo(x+w,y,x+w,y+h,r);
    ctx.arcTo(x+w,y+h,x,y+h,r);
    ctx.arcTo(x,y+h,x,y,r);
    ctx.arcTo(x,y,x+w,y,r);
    ctx.closePath();
  }

  function drawMisbaha(ts) {
    if (!ctx) return;
    resizeCanvas();
    ctx.clearRect(0,0,W,H);
    const colors = getBeadColors();
    const cx = W/2;
    const cy = H * 0.58;
    const rx = W * 0.42;
    const ry = H * 0.32;
    const total = 100;
    // draw string
    ctx.save();
    ctx.beginPath();
    for (let i=0;i<=180;i++) {
      const a = Math.PI + (i/180)*Math.PI;
      const x = cx + Math.cos(a)*rx;
      const y = cy + Math.sin(a)*ry;
      i===0?ctx.moveTo(x,y):ctx.lineTo(x,y);
    }
    ctx.strokeStyle = 'rgba(212,168,83,0.22)';
    ctx.lineWidth = Math.max(2, W*0.004);
    ctx.stroke();
    ctx.restore();

    // active marker at top center of arc (angle = -PI/2)
    const markerAngle = -Math.PI/2;

    // beadOffset means how many beads have passed the marker; bead 1 is at marker when offset=0
    // We render beads positioned along arc relative to marker.
    const baseBeadR = Math.min(W,H) * 0.028;
    const visibleRange = 14; // beads on each side

    // build list with depth sorting (draw far first)
    const beads = [];
    for (let i = -visibleRange; i <= visibleRange; i++) {
      const beadNum = mod(Math.round(state.count) - i, total) + 1; // 1..100
      // position along arc: i=0 is at marker
      const tPos = i / total; // fraction around semicircle
      const a = markerAngle + tPos * Math.PI; // map across arc span
      // Use a semicircle arc: -PI (left) to 0 (right), marker at -PI/2
      const arcA = Math.PI + ((i + total/4) / total) * Math.PI * 2; // full-ish loop mapped
      // Better: map i to angle on the visible semicircle
      const angleOnArc = -Math.PI/2 + (i * (Math.PI / 22));
      const x = cx + Math.cos(angleOnArc) * rx;
      const y = cy + Math.sin(angleOnArc) * ry;
      const depth = Math.sin(angleOnArc); // -1 top, 0 sides, 1 bottom
      const scale = 0.72 + (1 - (depth+1)/2) * 0.45;
      const type = beadType(beadNum);
      beads.push({ i, beadNum, x, y, depth, scale, type, angleOnArc });
    }
    beads.sort((a,b) => b.depth - a.depth);

    for (const b of beads) {
      const typeR = b.type === 'imam' ? baseBeadR*1.15 : b.type === 'marker' ? baseBeadR*1.05 : baseBeadR;
      const r = typeR * b.scale;
      const alpha = 0.45 + (1 - (b.depth+1)/2) * 0.55;
      const rot = b.angleOnArc + Math.PI/2;
      drawBead(b.x, b.y, r, b.type, rot, colors, Math.max(0.25, Math.min(1, alpha)));
      // bead number for special beads
      if (b.type !== 'normal' && b.scale > 0.85) {
        ctx.save();
        ctx.globalAlpha = Math.max(0.3, alpha);
        ctx.fillStyle = b.type === 'imam' ? colors.accent : 'rgba(255,255,255,0.85)';
        ctx.font = `700 ${Math.max(8, r*0.7)}px Cairo, sans-serif`;
        ctx.textAlign = 'center'; ctx.textBaseline = 'middle';
        const label = b.beadNum === 100 ? '١٠٠' : b.beadNum === 30 ? '٣٠' : b.beadNum === 60 ? '٦٠' : '٩٠';
        if (b.type !== 'imam') ctx.fillText(label, b.x, b.y);
        ctx.restore();
      }
    }

    // active point glow
    const ax = cx + Math.cos(-Math.PI/2) * rx;
    const ay = cy + Math.sin(-Math.PI/2) * ry;
    const glow = ctx.createRadialGradient(ax, ay, 2, ax, ay, baseBeadR*2.2);
    glow.addColorStop(0, 'rgba(212,168,83,0.35)');
    glow.addColorStop(1, 'rgba(212,168,83,0)');
    ctx.fillStyle = glow;
    ctx.beginPath(); ctx.arc(ax, ay, baseBeadR*2.2, 0, Math.PI*2); ctx.fill();

    animFrame = requestAnimationFrame(drawMisbaha);
  }

  function mod(n, m) { return ((n % m) + m) % m; }

  // ---------- Backgrounds & Materials ----------
  function applyBackground() {
    const layer = $('#bg-layer');
    layer.className = 'bg-layer';
    layer.style.backgroundImage = '';
    layer.style.setProperty('--solid-bg', state.solidBg || '#0a0f14');
    const bg = BACKGROUNDS.find(b => b.id === state.background) || BACKGROUNDS[0];
    if (bg.id === 'custom' && state.customBg) {
      layer.classList.add('custom');
      layer.style.backgroundImage = `url('${state.customBg}')`;
    } else if (bg.id === 'solid') {
      layer.classList.add('solid');
    } else {
      layer.classList.add(bg.class);
    }
  }

  function renderBackgroundOptions() {
    const wrap = $('#bg-options');
    wrap.innerHTML = '';
    BACKGROUNDS.forEach(bg => {
      const btn = document.createElement('button');
      btn.className = 'option-card' + (state.background === bg.id ? ' active' : '');
      const sw = document.createElement('div');
      sw.className = 'option-swatch';
      if (bg.id === 'arabesque-a') sw.style.background = 'linear-gradient(135deg,#0d2a2a,#143d35)';
      else if (bg.id === 'arabesque-b') sw.style.background = 'linear-gradient(135deg,#1b1230,#2a1a45)';
      else if (bg.id === 'arabesque-c') sw.style.background = 'linear-gradient(135deg,#081226,#16284a)';
      else if (bg.id === 'solid') sw.style.background = state.solidBg || '#0a0f14';
      else sw.style.background = state.customBg ? `url('${state.customBg}') center/cover` : 'linear-gradient(135deg,#333,#111)';
      const label = document.createElement('span');
      label.textContent = bg.name[state.lang] || bg.name.en;
      btn.appendChild(sw); btn.appendChild(label);
      btn.addEventListener('click', () => {
        state.background = bg.id;
        if (bg.id === 'solid') {
          const c = window.prompt('Color', state.solidBg || '#0a0f14');
          if (c) state.solidBg = c;
        }
        saveState(); applyBackground(); renderBackgroundOptions();
      });
      wrap.appendChild(btn);
    });
  }

  function applyMaterial(matId, save=true) {
    const m = MATERIALS.find(x => x.id === matId) || MATERIALS[0];
    state.material = m.id;
    state.beadColor = m.bead;
    state.accentColor = m.accent;
    state.tasselColor = m.tassel;
    document.documentElement.style.setProperty('--bead-main', m.bead);
    document.documentElement.style.setProperty('--bead-accent', m.accent);
    document.documentElement.style.setProperty('--tassel', m.tassel);
    $('#bead-color').value = m.bead;
    $('#accent-color').value = m.accent;
    $('#tassel-color').value = m.tassel;
    if (save) saveState();
    renderMaterialOptions();
  }

  function renderMaterialOptions() {
    const wrap = $('#material-options');
    wrap.innerHTML = '';
    MATERIALS.forEach(m => {
      const btn = document.createElement('button');
      btn.className = 'option-card' + (state.material === m.id ? ' active' : '');
      const sw = document.createElement('div');
      sw.className = 'option-swatch';
      sw.style.background = `linear-gradient(135deg, ${m.accent}, ${m.bead})`;
      const label = document.createElement('span');
      label.textContent = m.name[state.lang] || m.name.en;
      btn.appendChild(sw); btn.appendChild(label);
      btn.addEventListener('click', () => applyMaterial(m.id));
      wrap.appendChild(btn);
    });
  }

  // ---------- Dhikr UI ----------
  function renderDhikrList() {
    const wrap = $('#dhikr-list');
    wrap.innerHTML = '';
    state.dhikrs.forEach(d => {
      const item = document.createElement('button');
      item.className = 'dhikr-item' + (d.id === state.activeDhikrId ? ' active' : '');
      item.innerHTML = `<div class="dhikr-item-title"></div><div class="dhikr-item-meta"></div>`;
      item.querySelector('.dhikr-item-title').textContent = d.text;
      item.querySelector('.dhikr-item-meta').textContent = `${t('repetitions')}: ${d.count || d.countValue || t('any')}`;
      item.addEventListener('click', () => { setActiveDhikr(d.id); closeDhikrDrawer(); });
      wrap.appendChild(item);
    });
  }

  function renderDhikrManager() {
    const wrap = $('#dhikr-manager-list');
    wrap.innerHTML = '';
    state.dhikrs.forEach(d => {
      const item = document.createElement('div');
      item.className = 'dhikr-manager-item';
      const info = document.createElement('div');
      info.className = 'dhikr-manager-info';
      info.innerHTML = `<div class="dhikr-item-title" style="font-size:.95rem"></div><div class="dhikr-item-meta"></div>`;
      info.querySelector('.dhikr-item-title').textContent = d.text;
      info.querySelector('.dhikr-item-meta').textContent = `${d.count || d.countValue || t('any')}`;
      const actions = document.createElement('div');
      actions.className = 'dhikr-manager-actions';
      const editBtn = document.createElement('button');
      editBtn.className = 'small-btn'; editBtn.textContent = t('edit');
      editBtn.addEventListener('click', () => openDhikrModal(d.id));
      actions.appendChild(editBtn);
      item.appendChild(info); item.appendChild(actions);
      wrap.appendChild(item);
    });
  }

  function openDhikrModal(id=null) {
    editingDhikrId = id;
    const d = id ? state.dhikrs.find(x => x.id === id) : null;
    $('#modal-title').textContent = id ? t('edit') : t('addDhikr');
    $('#modal-dhikr-text').value = d ? d.text : '';
    $('#modal-dhikr-count').value = d ? (d.count || '') : '100';
    $('#modal-dhikr-virtue').value = d ? (d.virtue || '') : '';
    $('#modal-dhikr-translit').value = d ? (d.translit || '') : '';
    $('#modal-dhikr-translation').value = d ? (d.translation || '') : '';
    $('#modal-delete').style.display = id ? '' : 'none';
    $('#modal-backdrop').classList.add('open');
    $('#dhikr-modal').classList.add('open');
    $('#dhikr-modal').setAttribute('aria-hidden','false');
  }

  function closeDhikrModal() {
    editingDhikrId = null;
    $('#modal-backdrop').classList.remove('open');
    $('#dhikr-modal').classList.remove('open');
    $('#dhikr-modal').setAttribute('aria-hidden','true');
  }

  function parseCountValue(countStr) {
    if (!countStr) return 0;
    const s = String(countStr).trim();
    const m = s.match(/(\d+)/);
    if (!m) return 0;
    return parseInt(m[1], 10) || 0;
  }

  function saveDhikrFromModal() {
    const text = $('#modal-dhikr-text').value.trim();
    if (!text) return;
    const countStr = $('#modal-dhikr-count').value.trim() || t('any');
    const virtue = $('#modal-dhikr-virtue').value.trim();
    const translit = $('#modal-dhikr-translit').value.trim();
    const translation = $('#modal-dhikr-translation').value.trim();
    const countValue = parseCountValue(countStr);
    if (editingDhikrId) {
      const d = state.dhikrs.find(x => x.id === editingDhikrId);
      if (d) Object.assign(d, { text, count: countStr, countValue, virtue, translit, translation });
    } else {
      const nd = { id: uid(), text, count: countStr, countValue, virtue, translit, translation };
      state.dhikrs.push(nd);
      state.activeDhikrId = nd.id;
      state.count = 0; beadOffset = 0;
    }
    saveState();
    closeDhikrModal();
    renderDhikrSection(); renderDhikrList(); renderDhikrManager();
  }

  function deleteDhikrFromModal() {
    if (!editingDhikrId) return;
    if (state.dhikrs.length <= 1) return;
    state.dhikrs = state.dhikrs.filter(x => x.id !== editingDhikrId);
    if (state.activeDhikrId === editingDhikrId) {
      state.activeDhikrId = state.dhikrs[0].id;
      state.count = 0; beadOffset = 0;
    }
    saveState();
    closeDhikrModal();
    renderDhikrSection(); renderDhikrList(); renderDhikrManager();
  }

  // ---------- Drawers / Modal ----------
  function openSettings() { $('#settings-backdrop').classList.add('open'); $('#settings-drawer').classList.add('open'); $('#settings-drawer').setAttribute('aria-hidden','false'); }
  function closeSettings() { $('#settings-backdrop').classList.remove('open'); $('#settings-drawer').classList.remove('open'); $('#settings-drawer').setAttribute('aria-hidden','true'); }
  function openDhikrDrawer() { $('#dhikr-backdrop').classList.add('open'); $('#dhikr-drawer').classList.add('open'); $('#dhikr-drawer').setAttribute('aria-hidden','false'); }
  function closeDhikrDrawer() { $('#dhikr-backdrop').classList.remove('open'); $('#dhikr-drawer').classList.remove('open'); $('#dhikr-drawer').setAttribute('aria-hidden','true'); }

  function bindEvents() {
    $('#btn-settings').addEventListener('click', openSettings);
    $('#btn-close-settings').addEventListener('click', closeSettings);
    $('#settings-backdrop').addEventListener('click', closeSettings);
    $('#btn-dhikr-list').addEventListener('click', openDhikrDrawer);
    $('#btn-close-dhikr').addEventListener('click', closeDhikrDrawer);
    $('#dhikr-backdrop').addEventListener('click', closeDhikrDrawer);

    $('#btn-increment').addEventListener('click', () => increment('manual'));
    $('#btn-reset').addEventListener('click', () => resetCounter(true));
    $('#btn-auto').addEventListener('click', toggleAuto);

    $('#virtue-toggle').addEventListener('click', () => {
      const card = $('#virtue-card');
      const open = card.dataset.open === '1';
      card.dataset.open = open ? '0' : '1';
      card.classList.toggle('open', !open);
      $('#virtue-toggle').classList.toggle('open', !open);
    });
    $('#virtue-card').dataset.open = '1';

    $('#completion-close').addEventListener('click', () => {
      $('#completion-overlay').classList.remove('open');
      resetCounter(false);
    });
    $('#completion-overlay').addEventListener('click', (e) => {
      if (e.target.id === 'completion-overlay') { $('#completion-overlay').classList.remove('open'); resetCounter(false); }
    });

    // Settings
    $('#bg-upload').addEventListener('change', (e) => {
      const f = e.target.files && e.target.files[0];
      if (!f) return;
      const reader = new FileReader();
      reader.onload = () => {
        state.customBg = String(reader.result);
        state.background = 'custom';
        saveState(); applyBackground(); renderBackgroundOptions();
      };
      reader.readAsDataURL(f);
    });

    $('#bead-color').addEventListener('input', (e) => { state.beadColor = e.target.value; document.documentElement.style.setProperty('--bead-main', state.beadColor); saveState(); });
    $('#accent-color').addEventListener('input', (e) => { state.accentColor = e.target.value; document.documentElement.style.setProperty('--bead-accent', state.accentColor); saveState(); });
    $('#tassel-color').addEventListener('input', (e) => { state.tasselColor = e.target.value; document.documentElement.style.setProperty('--tassel', state.tasselColor); saveState(); });

    $('#target-select').addEventListener('change', (e) => {
      state.targetMode = e.target.value;
      $('#target-custom').style.display = state.targetMode === 'custom' ? '' : 'none';
      if (state.count > getTarget()) state.count = getTarget();
      saveState(); renderDhikrSection();
    });
    $('#target-custom').addEventListener('change', (e) => {
      state.customTarget = Math.max(1, parseInt(e.target.value,10)||100);
      if (state.count > getTarget()) state.count = getTarget();
      saveState(); renderDhikrSection();
    });

    $('#toggle-virtue').addEventListener('change', (e) => { state.showVirtue = e.target.checked; saveState(); renderDhikrSection(); });
    $('#toggle-repetition').addEventListener('change', (e) => { state.showRepetition = e.target.checked; saveState(); renderDhikrSection(); });
    $('#toggle-sound').addEventListener('change', (e) => { state.sound = e.target.checked; saveState(); });
    $('#toggle-vibration').addEventListener('change', (e) => { state.vibration = e.target.checked; saveState(); });

    $('#speed-range').addEventListener('input', (e) => {
      state.speedMs = parseInt(e.target.value, 10);
      $('#speed-value').textContent = state.speedMs + 'ms';
      $$('#speed-presets .chip').forEach(c => c.classList.toggle('active', parseInt(c.dataset.speed,10) === state.speedMs));
      if (autoTimer) { stopAuto(); startAuto(); }
      saveState();
    });
    $$('#speed-presets .chip').forEach(chip => {
      chip.addEventListener('click', () => {
        state.speedMs = parseInt(chip.dataset.speed, 10);
        $('#speed-range').value = String(state.speedMs);
        $('#speed-value').textContent = state.speedMs + 'ms';
        $$('#speed-presets .chip').forEach(c => c.classList.remove('active'));
        chip.classList.add('active');
        if (autoTimer) { stopAuto(); startAuto(); }
        saveState();
      });
    });

    $('#language-select').addEventListener('change', (e) => { state.lang = e.target.value; saveState(); applyI18n(); renderDhikrSection(); });
    $('#toggle-translit').addEventListener('change', (e) => { state.showTranslit = e.target.checked; saveState(); renderDhikrSection(); });

    $('#btn-add-dhikr').addEventListener('click', () => openDhikrModal(null));
    $('#modal-cancel').addEventListener('click', closeDhikrModal);
    $('#modal-backdrop').addEventListener('click', closeDhikrModal);
    $('#modal-save').addEventListener('click', saveDhikrFromModal);
    $('#modal-delete').addEventListener('click', deleteDhikrFromModal);

    // Stage tap/swipe to increment
    const stage = $('#misbaha-stage');
    let touchStartX = 0, touchStartY = 0, touchMoved = false;
    stage.addEventListener('click', (e) => { if (!touchMoved) increment('tap'); });
    stage.addEventListener('touchstart', (e) => {
      const t = e.touches[0]; touchStartX = t.clientX; touchStartY = t.clientY; touchMoved = false;
    }, {passive:true});
    stage.addEventListener('touchmove', (e) => {
      const t = e.touches[0];
      if (Math.abs(t.clientX - touchStartX) > 10 || Math.abs(t.clientY - touchStartY) > 10) touchMoved = true;
    }, {passive:true});
    stage.addEventListener('touchend', (e) => {
      if (touchMoved) {
        // swipe counts as increment
        increment('swipe');
      }
    }, {passive:true});

    document.addEventListener('keydown', (e) => {
      if (e.code === 'Space' && !['INPUT','TEXTAREA','SELECT'].includes(document.activeElement.tagName)) {
        e.preventDefault(); increment('keyboard');
      }
    });
  }

  function syncSettingsUI() {
    $('#language-select').value = state.lang;
    $('#toggle-translit').checked = !!state.showTranslit;
    $('#toggle-virtue').checked = !!state.showVirtue;
    $('#toggle-repetition').checked = !!state.showRepetition;
    $('#toggle-sound').checked = !!state.sound;
    $('#toggle-vibration').checked = !!state.vibration;
    $('#target-select').value = state.targetMode;
    $('#target-custom').style.display = state.targetMode === 'custom' ? '' : 'none';
    $('#target-custom').value = state.customTarget;
    $('#speed-range').value = String(state.speedMs);
    $('#speed-value').textContent = state.speedMs + 'ms';
    $$('#speed-presets .chip').forEach(c => c.classList.toggle('active', parseInt(c.dataset.speed,10) === state.speedMs));
    $('#bead-color').value = state.beadColor;
    $('#accent-color').value = state.accentColor;
    $('#tassel-color').value = state.tasselColor;
  }

  function init() {
    setupCanvas();
    bindEvents();
    syncSettingsUI();
    applyMaterial(state.material, false);
    // reapply custom colors (material may override)
    state.beadColor = state.beadColor || $('#bead-color').value;
    state.accentColor = state.accentColor || $('#accent-color').value;
    state.tasselColor = state.tasselColor || $('#tassel-color').value;
    document.documentElement.style.setProperty('--bead-main', state.beadColor);
    document.documentElement.style.setProperty('--bead-accent', state.accentColor);
    document.documentElement.style.setProperty('--tassel', state.tasselColor);
    $('#bead-color').value = state.beadColor;
    $('#accent-color').value = state.accentColor;
    $('#tassel-color').value = state.tasselColor;
    applyBackground();
    applyI18n();
    renderDhikrSection();
    renderDhikrList();
    renderDhikrManager();
    renderBackgroundOptions();
    renderMaterialOptions();
    requestAnimationFrame(drawMisbaha);
  }

  if (document.readyState === 'loading') document.addEventListener('DOMContentLoaded', init);
  else init();
})();
