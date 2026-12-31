// Exact Kadıköy–Moda coordinates & literary data matching the native Android GameModels.kt

export const LITERARY_BACKGROUNDS = [
  {
    id: "ROMANCI",
    label: "Romancı",
    description: "Moda'da kendi hayatını ve hikâyesini kuran yazar.",
    startMoney: 9500,
    startReputation: 12,
    qualityBonus: 8
  },
  {
    id: "SAIR",
    label: "Şair & Sanatçı",
    description: "Sanat, müzik ve estetik tutkunu duyarlı ruh.",
    startMoney: 8200,
    startReputation: 18,
    qualityBonus: 10
  },
  {
    id: "EDITOR",
    label: "Tasarımcı & Editör",
    description: "Düzenli, bağlantıları güçlü şehir profesyoneli.",
    startMoney: 13500,
    startReputation: 25,
    qualityBonus: 6
  },
  {
    id: "GAZETECI",
    label: "Kültür Gezgini",
    description: "İnsan ilişkileri güçlü, meraklı şehir kâşifi.",
    startMoney: 11000,
    startReputation: 20,
    qualityBonus: 5
  }
];

export const DISTRICT_VENUES = [
  {
    id: "HOME",
    title: "Evim",
    subtitle: "Kişisel yazı masan & huzurlu stüdyon",
    x: 0.0,
    z: 0.0,
    w: 14.0,
    d: 11.2,
    roofHex: "#9F4D3A",
    wallHex: "#F2E6D0",
    districtLabel: "Kadıköy–Moda",
    hasDesk: true,
    qualityBonus: 14,
    isPublisher: false,
    publisherHouseName: ""
  },
  {
    id: "CAFE",
    title: "Moda Kafe",
    subtitle: "Kahve, kruvasan & canlı sohbet",
    x: -16.5,
    z: -15.5,
    w: 7.6,
    d: 6.2,
    roofHex: "#A84A35",
    wallHex: "#F3E8D4",
    districtLabel: "Kadıköy–Moda",
    hasDesk: true,
    qualityBonus: 12,
    isPublisher: false,
    publisherHouseName: ""
  },
  {
    id: "TEA_GARDEN",
    title: "Moda Çay Bahçesi",
    subtitle: "Semaver çayı, deniz havası & ilham",
    x: -18.5,
    z: 13.5,
    w: 8.6,
    d: 6.4,
    roofHex: "#2F6E7E",
    wallHex: "#EFE6D2",
    districtLabel: "Kadıköy Sahil",
    hasDesk: true,
    qualityBonus: 16,
    isPublisher: false,
    publisherHouseName: ""
  },
  {
    id: "PARK",
    title: "Sahil Parkı",
    subtitle: "Yürüyüş, martılar & temiz hava",
    x: -28.0,
    z: 13.8,
    w: 8.4,
    d: 6.8,
    roofHex: "#4F6F61",
    wallHex: "#DCE8D5",
    districtLabel: "Kadıköy Sahil",
    hasDesk: false,
    qualityBonus: 10,
    isPublisher: false,
    publisherHouseName: ""
  },
  {
    id: "BOOKSTORE",
    title: "Sahaflar & Kütüphane",
    subtitle: "Nadir kitaplar & +%25 yazı bonusu",
    x: -26.5,
    z: -15.5,
    w: 7.8,
    d: 6.4,
    roofHex: "#3A5A6B",
    wallHex: "#ECE5D5",
    districtLabel: "Cağaloğlu",
    hasDesk: true,
    qualityBonus: 25,
    isPublisher: false,
    publisherHouseName: ""
  },
  {
    id: "OFFICE",
    title: "Kariyer Merkezi",
    subtitle: "İş bağlantıları & yazarlık atölyesi",
    x: 17.5,
    z: -15.5,
    w: 8.4,
    d: 6.8,
    roofHex: "#2F4E68",
    wallHex: "#E3E7EC",
    districtLabel: "Merkez Bulvar",
    hasDesk: false,
    qualityBonus: 10,
    isPublisher: false,
    publisherHouseName: ""
  },
  {
    id: "MARKET",
    title: "Tasarım & Kuyumcu",
    subtitle: "Kitap kapağı esinleri & Bahariye butikleri",
    x: 17.5,
    z: 12.8,
    w: 7.4,
    d: 6.0,
    roofHex: "#C99A4E",
    wallHex: "#F5EFE2",
    districtLabel: "Bahariye",
    hasDesk: false,
    qualityBonus: 8,
    isPublisher: false,
    publisherHouseName: ""
  },
  {
    id: "PIER",
    title: "Marmara İskelesi",
    subtitle: "Vapur, gün batımı & meydan buluşması",
    x: 0.0,
    z: 22.0,
    w: 6.6,
    d: 9.2,
    roofHex: "#8A6240",
    wallHex: "#A67C52",
    districtLabel: "Marmara Kıyısı",
    hasDesk: false,
    qualityBonus: 12,
    isPublisher: false,
    publisherHouseName: ""
  },
  {
    id: "PUB_MODA_CIZGI",
    title: "Moda Çizgi Yayınları",
    subtitle: "Yayınevi · Modern Şehir Edebiyatı",
    x: 28.0,
    z: 12.8,
    w: 7.8,
    d: 6.2,
    roofHex: "#A84A35",
    wallHex: "#F4ECE0",
    districtLabel: "Kadıköy–Moda",
    hasDesk: false,
    qualityBonus: 0,
    isPublisher: true,
    publisherHouseName: "Moda Çizgi Yayınları"
  },
  {
    id: "PUB_ANADOLU",
    title: "Anadolu Kültür",
    subtitle: "Yayınevi · Şiir, Deneme & Felsefe",
    x: -38.0,
    z: -15.5,
    w: 8.2,
    d: 6.8,
    roofHex: "#4F6F61",
    wallHex: "#EDE6D8",
    districtLabel: "Cağaloğlu / Babıâli",
    hasDesk: false,
    qualityBonus: 0,
    isPublisher: true,
    publisherHouseName: "Anadolu Kültür"
  },
  {
    id: "PUB_PERA",
    title: "Pera Edebiyat",
    subtitle: "Yayınevi · Çağdaş Roman & Öykü",
    x: -24.0,
    z: -31.0,
    w: 8.6,
    d: 7.2,
    roofHex: "#7C3E4F",
    wallHex: "#F2E9DF",
    districtLabel: "Beyoğlu / Pera",
    hasDesk: false,
    qualityBonus: 0,
    isPublisher: true,
    publisherHouseName: "Pera Edebiyat"
  },
  {
    id: "PUB_BOSPHORUS",
    title: "Bosphorus Kitap",
    subtitle: "Yayınevi · Tarihi Kurgu & Anı",
    x: 28.0,
    z: -15.5,
    w: 8.4,
    d: 6.8,
    roofHex: "#2F6E7E",
    wallHex: "#E7ECF0",
    districtLabel: "Karaköy / Galata",
    hasDesk: false,
    qualityBonus: 0,
    isPublisher: true,
    publisherHouseName: "Bosphorus Kitap"
  },
  {
    id: "PUB_MARMARA",
    title: "Marmara Prestige",
    subtitle: "Yayınevi · Çok Satan & Çeviri",
    x: 22.0,
    z: -31.0,
    w: 9.2,
    d: 7.4,
    roofHex: "#1B2A38",
    wallHex: "#EFE8D6",
    districtLabel: "Beşiktaş / Boğaz",
    hasDesk: false,
    qualityBonus: 0,
    isPublisher: true,
    publisherHouseName: "Marmara Prestige"
  }
];

export const TURKISH_PUBLISHERS = [
  {
    name: "Moda Çizgi Yayınları",
    specialty: "Modern Şehir Edebiyatı",
    minQuality: 30,
    royaltyRate: 11,
    advanceBase: 7000,
    editorName: "Ece Yılmaz",
    personality: "Modern & Sıcak",
    districtLabel: "Kadıköy–Moda",
    accentHex: "#A84A35"
  },
  {
    name: "Anadolu Kültür",
    specialty: "Şiir, Deneme & Felsefe",
    minQuality: 40,
    royaltyRate: 10,
    advanceBase: 8500,
    editorName: "Hüseyin Bey",
    personality: "Felsefi & Özgün",
    districtLabel: "Cağaloğlu / Babıâli",
    accentHex: "#4F6F61"
  },
  {
    name: "Pera Edebiyat",
    specialty: "Çağdaş Roman & Öykü",
    minQuality: 45,
    royaltyRate: 12,
    advanceBase: 12000,
    editorName: "Leyla Demirkan",
    personality: "Edebi & Derin",
    districtLabel: "Beyoğlu / Pera",
    accentHex: "#7C3E4F"
  },
  {
    name: "Bosphorus Kitap",
    specialty: "Tarihi Kurgu & Anı",
    minQuality: 60,
    royaltyRate: 15,
    advanceBase: 22000,
    editorName: "Tarık Aksoy",
    personality: "Tarihsel & Titiz",
    districtLabel: "Karaköy / Galata",
    accentHex: "#2F6E7E"
  },
  {
    name: "Marmara Prestige",
    specialty: "Çok Satan & Çeviri Adayı",
    minQuality: 72,
    royaltyRate: 18,
    advanceBase: 38000,
    editorName: "Kemal Soylu",
    personality: "Ticari & Vizyoner",
    districtLabel: "Beşiktaş / Boğaz",
    accentHex: "#1B2A38"
  }
];

export const PUBLISHING_STAGE_LABELS = {
  DRAFT: "Taslak Yazımı",
  BETA_READER: "Ön Okuma & Beta",
  BOARD_REVIEW: "Yayın Kurulu",
  CONTRACT: "Sözleşme",
  EDITING: "Editörlük & Redaksiyon",
  COVER_LAYOUT: "Kapak & Mizanpaj",
  PRINT_SPEC: "Baskı & Cilt Ayarı",
  ISBN_BANDROL: "ISBN & Bandrol",
  PRINTING: "Matbaa",
  DISTRIBUTION: "Dağıtım & Kitapçılar",
  PUBLISHED: "Yayımlandı"
};

export const GENRES = [
  "Roman",
  "Öykü",
  "Şiir",
  "Deneme",
  "Tarihi Kurgu",
  "Polisiye"
];

export const COVER_COLORS = [
  "#A84A35",
  "#2F6E7E",
  "#1B2A38",
  "#4F6F61",
  "#8E5C3E",
  "#7C3E4F"
];

export const OUTFIT_COLORS = [
  "#2F6E7E",
  "#A84A35",
  "#1E2D3D",
  "#4F6F61",
  "#8A6D4F",
  "#7A4A5C",
  "#D49B38"
];

export const SKIN_TONES = [
  "#F6DEC8",
  "#E8BFA0",
  "#D49B72",
  "#B87A52",
  "#8D5538"
];

export const LITERARY_PROMPTS = [
  "Moda İskelesi'nde eski bir vapur düdüğü çalarken, cebinden çıkardığı sararmış zarfın üzerinde kendi adı yazıyordu...",
  "Bahariye Caddesi'ndeki sahafta bulduğu 1928 baskısı şiir kitabının kenarına kurşun kalemle düşülmüş bir not: “Beni rıhtımda bekle.”",
  "Cağaloğlu'nun dar yokuşlarından inerken matbaa mürekkebinin kokusu havaya karışıyordu; ilk romanının baskısı az önce bitmişti.",
  "Gece yarısı Moda sahilinde denize vuran ay ışığı, zihnindeki düğümü çözmüştü: Katil aslında hiç gitmemişti.",
  "Kütüphanenin yüksek pencerelerinden süzülen ikindi güneşi, masadaki daktilo tuşlarında altın rengi parıldıyordu.",
  "Çay bardağındaki son yudum soğurken, daktilonun şaryosu hızla sola kaydı; son cümlenin noktası kâğıdı delmişti.",
  "Karaköy rıhtımında martılar çığlık çığlığa uçuşurken, sislerin arasından beliren eski bir posta vapuru bütün geçmişi geri getirdi."
];

export const QUICK_CHAT_PHRASES = [
  "Moda Meydanı'ndan selamlar!",
  "Çay Bahçesi'nde ilham arıyorum",
  "Yeni taslağa başladım!",
  "Yayınevi görüşmem var, şans dileyin"
];

export function findNearestVenue(x, z) {
  let best = DISTRICT_VENUES[0];
  let bestDist = Infinity;
  for (const v of DISTRICT_VENUES) {
    const d = Math.hypot(v.x - x, v.z - z);
    if (d < bestDist) {
      bestDist = d;
      best = v;
    }
  }
  return { venue: best, distance: bestDist };
}

export function analyzeManuscriptText(text, venueBonusPct = 14, backgroundBonus = 0) {
  const cleanWords = (text || "")
    .toLowerCase()
    .split(/[^a-zçğıöşü0-9]+/i)
    .filter(Boolean);
  const wordCount = cleanWords.length;
  const uniqueCount = new Set(cleanWords).size;
  const lexicalDiversityPct =
    wordCount > 0 ? Math.min(100, Math.round((uniqueCount / wordCount) * 100)) : 0;
  const paragraphs = Math.max(
    text && text.trim().length > 0 ? 1 : 0,
    (text || "").split(/\n\s*\n/).filter((p) => p.trim().length > 0).length
  );
  const quotes = ((text || "").match(/["“”—]/g) || []).length;
  const dashLines = (text || "")
    .split("\n")
    .filter((l) => {
      const t = l.trimStart();
      return t.startsWith("-") || t.startsWith("—");
    }).length;
  const dialogueCount = Math.floor(quotes / 2) + dashLines;

  const baseLengthScore = Math.min(38, Math.floor(wordCount / 3));
  const diversityScore = Math.round(lexicalDiversityPct * 0.28);
  const structureScore = Math.min(14, paragraphs * 4);
  const dialogueScore = Math.min(14, dialogueCount * 4);
  const rawQuality = Math.max(
    0,
    Math.min(90, baseLengthScore + diversityScore + structureScore + dialogueScore + backgroundBonus)
  );
  const totalQuality = Math.max(
    10,
    Math.min(100, Math.round(rawQuality * (1 + venueBonusPct / 100)))
  );

  return {
    wordCount,
    lexicalDiversityPct,
    paragraphCount: paragraphs,
    dialogueCount,
    venueBonusPct,
    totalQuality
  };
}

export function formatPlatformBadge(platform) {
  if (platform === "ANDROID") return { label: "APK", cls: "badge-apk" };
  if (platform === "IOS") return { label: "iOS", cls: "badge-ios" };
  return { label: "WEB", cls: "badge-web" };
}

export function escapeHtml(str) {
  return String(str ?? "")
    .replace(/&/g, "&amp;")
    .replace(/</g, "&lt;")
    .replace(/>/g, "&gt;")
    .replace(/"/g, "&quot;")
    .replace(/'/g, "&#39;");
}
