// 5-Step Turkish Publisher Meeting Engine matching Android's PublisherMeetingState

export const MEETING_STEPS = [
  { key: "GREETING", order: 1, label: "Karşılama" },
  { key: "PITCH", order: 2, label: "Sunum" },
  { key: "CRITIQUE", order: 3, label: "Eleştiri" },
  { key: "NEGOTIATION", order: 4, label: "Pazarlık" },
  { key: "DECISION", order: 5, label: "Karar" }
];

function buildChoicesForStep(stepKey, house, state) {
  if (stepKey === "GREETING") {
    return [
      {
        id: "warm",
        label: "Sıcak ve edebi bir selamla sohbeti başlat",
        subtitle: "Güven artar, samimi atmosfer oluşur",
        toneTag: "Samimi",
        spokenText: `${house.editorName}, çayınız çok güzelmiş. ${house.name} kataloğunu yakından takip ediyorum; dosyamı burada değerlendirmek benim için kıymetli.`,
        trustDelta: 10,
        persuasionDelta: 4,
        royaltyDelta: 0,
        advanceFactor: 1.0,
        printRunDelta: 0,
        editorReply: "Çok zarifsiniz, teşekkür ederim! Katalog çizgimizi bilen yazarlarla çalışmak bizim için her zaman öncelik. Şimdi dosyanızı nasıl konumlandırdığınızı dinleyeyim."
      },
      {
        id: "confident",
        label: "Özgüvenli gir ve okur hedefini hemen vurgula",
        subtitle: "İkna gücü artar",
        toneTag: "Profesyonel",
        spokenText: `Teşekkürler ${house.editorName}. Vakit nakittir; bu dosyanın ${house.specialty.toLowerCase()} okurunda güçlü bir karşılık bulacağına eminim.`,
        trustDelta: 4,
        persuasionDelta: 10,
        royaltyDelta: 0,
        advanceFactor: 1.04,
        printRunDelta: 250,
        editorReply: "Ne istediğini bilen yazarları severim. O hâlde dosyanın kalbine geçelim: Okuru ilk sayfada ne yakalayacak?"
      },
      {
        id: "humble",
        label: "Alçakgönüllü yaklaş ve eleştirilere açık olduğunu söyle",
        subtitle: "Yayın kurulunun güvenini güçlendirir",
        toneTag: "Açık Fikirli",
        spokenText: "Önce tüm notlarınıza ve editoryal önerilerinize açık olduğumu belirtmek isterim. Birlikte çok daha güçlü bir baskı çıkarabiliriz.",
        trustDelta: 12,
        persuasionDelta: 2,
        royaltyDelta: 0,
        advanceFactor: 0.98,
        printRunDelta: 0,
        editorReply: "Bu yaklaşım editörler için altın değerinde. Şimdi hikâyenin özünü ve okur vaadini kısaca anlatır mısınız?"
      }
    ];
  }

  if (stepKey === "PITCH") {
    return [
      {
        id: "atmosphere",
        label: "İstanbul atmosferi ve karakter derinliğini öne çıkar",
        subtitle: "Edebi kalite algısını yükseltir",
        toneTag: "Edebi",
        spokenText: "Hikâye Kadıköy–Moda'dan Galata'ya uzanan gerçek bir şehir hafızası taşıyor. Okur karakterlerin iç sesiyle kendi geçmişini hatırlayacak.",
        trustDelta: 8,
        persuasionDelta: 10,
        royaltyDelta: 1,
        advanceFactor: 1.05,
        printRunDelta: 250,
        editorReply: "Şehir hafızası ve iç ses dengesi tam bizim yayın kurulumuzun aradığı tat! Peki editöryal eleştiriler gelirse nasıl ilerlemeyi düşünürsünüz?"
      },
      {
        id: "pace",
        label: "Sürükleyici tempo ve çok satan potansiyelini anlat",
        subtitle: "Tiraj & avans teklifini büyütür",
        toneTag: "Ticari",
        spokenText: "İlk bölümden itibaren güçlü bir merak kancası var. İmza günleri ve sosyal medya okur kulüpleriyle ilk baskıyı hızla tüketebiliriz.",
        trustDelta: 3,
        persuasionDelta: 12,
        royaltyDelta: 0,
        advanceFactor: 1.12,
        printRunDelta: 500,
        editorReply: "Satış ve kulüp stratejisi ikna edici görünüyor. Şimdi dürüst bir editör eleştirisi paylaşacağım."
      },
      {
        id: "original",
        label: "Özgün anlatım dili ve farklı kurguyu savun",
        subtitle: "Prestij ve güven kazandırır",
        toneTag: "Özgün",
        spokenText: "Klasik kalıpları kırmak istedim; diyaloglar ve bölümler birbirini ayna gibi yansıtıyor.",
        trustDelta: 7,
        persuasionDelta: 7,
        royaltyDelta: 1,
        advanceFactor: 1.02,
        printRunDelta: 0,
        editorReply: "Cesur bir ses. Yayınevimiz özgün kalemlere her zaman alan açar. Şimdi birkaç teknik notuma kulak verelim."
      }
    ];
  }

  if (stepKey === "CRITIQUE") {
    return [
      {
        id: "accept_edit",
        label: "Orta bölümlerdeki tempo notunu memnuniyetle kabul et",
        subtitle: "Güven +%12, karar ihtimali yükselir",
        toneTag: "İşbirlikçi",
        spokenText: "Çok haklısınız; üçüncü bölümde tempoyu sıkılaştırırsak finalin etkisi iki katına çıkacaktır. Redaksiyon takvimine tamamen uyarım.",
        trustDelta: 12,
        persuasionDelta: 8,
        royaltyDelta: 0,
        advanceFactor: 1.03,
        printRunDelta: 250,
        editorReply: "Harika bir esneklik! Kurulumuz bu tavrı çok takdir edecek. Şimdi sözleşme şartlarını konuşmaya geçebiliriz."
      },
      {
        id: "defend_voice",
        label: "Üslubunu gerekçeleriyle savun, küçük düzenlemeye açık ol",
        subtitle: "İkna +%10, telif şansı artar",
        toneTag: "Kararlı",
        spokenText: "Yavaş akan o sahne okura nefes aldırmak için bilinçli kurgulandı. Yine de diyalog ritmini birlikte gözden geçirebiliriz.",
        trustDelta: 4,
        persuasionDelta: 10,
        royaltyDelta: 1,
        advanceFactor: 1.05,
        printRunDelta: 0,
        editorReply: "Bilinçli tercihlerinizi duymak güzel. Bu konuda ortak noktayı bulacağımıza inanıyorum. Buyurun şartlara geçelim."
      },
      {
        id: "polish_promise",
        label: "Kapak ve final için özel çalışma sözü ver",
        subtitle: "Tanıtım ve güven artışı",
        toneTag: "Vizyoner",
        spokenText: "Final bölümünü bir kez daha cilalayıp, okur lansmanında okuyacağımız özel bir önsöz ekleyebilirim.",
        trustDelta: 9,
        persuasionDelta: 9,
        royaltyDelta: 0,
        advanceFactor: 1.06,
        printRunDelta: 300,
        grantsPromoSupport: true,
        editorReply: "Önsöz ve lansman fikri yönetim kurulunun hoşuna gidecek. Pazarlık masasına geçelim!"
      }
    ];
  }

  if (stepKey === "NEGOTIATION") {
    return [
      {
        id: "ask_royalty",
        label: "Telif oranında +%2 artış talep et",
        subtitle: "İyi ikna varsa telif büyür",
        toneTag: "Telif",
        spokenText: `İlk baskı ve sonraki edisyonlar için telif oranını %${Math.min(25, state.offeredRoyalty + 2)} seviyesine çekebilir miyiz?`,
        trustDelta: -3,
        persuasionDelta: 4,
        royaltyDelta: state.persuasionScore >= 52 ? 2 : 1,
        advanceFactor: 1.0,
        printRunDelta: 0,
        editorReply: state.persuasionScore >= 52
          ? "İkna edici bir sunum yaptınız; telif oranında isteğinizi karşılıyoruz."
          : "Telifte sembolik +1 puan esnetebilirim, daha fazlası bütçeyi zorlar."
      },
      {
        id: "ask_advance",
        label: "Avans bütçesini %15 artırmayı öner",
        subtitle: "Peşin imza ödemesini büyütür",
        toneTag: "Avans",
        spokenText: "Araştırma ve tanıtım sürecimi tam odaklanarak yürütebilmem için avans miktarında %15 iyileştirme talep ediyorum.",
        trustDelta: -2,
        persuasionDelta: 3,
        royaltyDelta: 0,
        advanceFactor: state.trustScore >= 55 ? 1.15 : 1.07,
        printRunDelta: 0,
        editorReply: state.trustScore >= 55
          ? "Güvenimiz tam. Avans bütçesini sizin için yukarı çektik."
          : "Kısmi bir artış yapabiliriz; risk dengesini korumamız gerekiyor."
      },
      {
        id: "ask_promo",
        label: "Büyük vitrin ve imza günü tanıtım desteği iste",
        subtitle: "Tanıtım ✓ + ilk baskı artışı",
        toneTag: "Tanıtım",
        spokenText: "Kadıköy ve Beyoğlu vitrinlerinde özel stant ile bir imza günü desteği verebilirseniz uzun vadeli bir sözleşmeye hazırım.",
        trustDelta: 6,
        persuasionDelta: 8,
        royaltyDelta: 0,
        advanceFactor: 1.02,
        printRunDelta: 500,
        grantsPromoSupport: true,
        editorReply: "Harika bir teklif! Kitapçı vitrin stantları ve imza günü takvimini sözleşmeye ekliyoruz."
      },
      {
        id: "fair_close",
        label: "Mevcut teklifi adil bul ve karara geç",
        subtitle: "Güven +%6, hızlı imza şansı",
        toneTag: "Uzlaşı",
        spokenText: "Teklifiniz gayet adil görünüyor. Uzun soluklu bir yayıncılık yolculuğu için artık karar aşamasına geçebiliriz.",
        trustDelta: 6,
        persuasionDelta: 4,
        royaltyDelta: 0,
        advanceFactor: 1.0,
        printRunDelta: 0,
        editorReply: "Uzlaşmacı tavrınız için teşekkürler! Şimdi yayın kurulu nihai kararını açıklıyor."
      }
    ];
  }

  return [];
}

export function createPublisherMeeting(venue, house, manuscripts, selectedMsId) {
  const chosenMs =
    manuscripts.find((m) => m.id === selectedMsId) ||
    manuscripts.find((m) => m.stage === "DRAFT") ||
    manuscripts[0] ||
    null;

  const qualityBoost = chosenMs ? Math.round((chosenMs.quality - house.minQuality) * 0.35) : -8;
  const trustScore = Math.max(25, Math.min(82, 54 + qualityBoost));
  const persuasionScore = Math.max(25, Math.min(80, 50 + qualityBoost));
  const offeredAdvance = Math.round(house.advanceBase * (chosenMs ? Math.max(0.75, chosenMs.quality / 65) : 1));
  const offeredPrintRun = chosenMs && chosenMs.quality >= 70 ? 2000 : chosenMs && chosenMs.quality >= 50 ? 1500 : 1000;

  const openingLine = chosenMs
    ? `Hoş geldiniz! Çayınız hazır. “${chosenMs.title}” dosyanızı inceledim (${chosenMs.wordCount} kelime, kalite ${chosenMs.quality}). ${house.minQuality} minimum beklentimize göre güzel bir görüşme olacak.`
    : `Hoş geldiniz! Henüz seçili bir taslağınız görünmüyor. İsterseniz yine de yayınevi çizgimizi ve sözleşme şartlarını konuşabiliriz; ancak imzalamak için Yazı Masası'nda bir taslak hazırlayın.`;

  const state = {
    venue,
    house,
    selectedManuscriptId: chosenMs?.id || "",
    step: "GREETING",
    offeredRoyalty: house.royaltyRate,
    offeredAdvance,
    offeredContractYears: 3,
    offeredPrintRun,
    trustScore,
    persuasionScore,
    promoSupportGranted: false,
    roundsLeft: 3,
    decision: "NEGOTIATING",
    transcript: [
      {
        speaker: house.editorName,
        text: openingLine,
        isEditor: true,
        toneTag: house.personality
      }
    ],
    currentChoices: []
  };

  state.currentChoices = buildChoicesForStep("GREETING", house, state);
  return state;
}

export function selectMeetingManuscript(state, ms) {
  const qualityBoost = Math.round((ms.quality - state.house.minQuality) * 0.35);
  const trustScore = Math.max(25, Math.min(85, 54 + qualityBoost));
  const persuasionScore = Math.max(25, Math.min(85, 50 + qualityBoost));
  const offeredAdvance = Math.round(state.house.advanceBase * Math.max(0.75, ms.quality / 65));
  return {
    ...state,
    selectedManuscriptId: ms.id,
    trustScore,
    persuasionScore,
    offeredAdvance,
    transcript: [
      ...state.transcript,
      {
        speaker: state.house.editorName,
        text: `Harika, şimdi “${ms.title}” dosyasını (Kalite: ${ms.quality}, ${ms.wordCount} kelime) masaya aldık.`,
        isEditor: true,
        toneTag: "Dosya"
      }
    ]
  };
}

export function applyMeetingChoice(state, choice, writerName) {
  const nextTrust = Math.max(0, Math.min(100, state.trustScore + (choice.trustDelta || 0)));
  const nextPersuasion = Math.max(0, Math.min(100, state.persuasionScore + (choice.persuasionDelta || 0)));
  const nextRoyalty = Math.max(6, Math.min(28, state.offeredRoyalty + (choice.royaltyDelta || 0)));
  const nextAdvance = Math.max(2000, Math.round(state.offeredAdvance * (choice.advanceFactor || 1)));
  const nextPrintRun = Math.max(500, Math.min(10000, state.offeredPrintRun + (choice.printRunDelta || 0)));
  const nextPromo = state.promoSupportGranted || Boolean(choice.grantsPromoSupport);

  let nextStep = state.step;
  let nextRounds = state.roundsLeft;

  if (state.step === "GREETING") {
    nextStep = "PITCH";
  } else if (state.step === "PITCH") {
    nextStep = "CRITIQUE";
  } else if (state.step === "CRITIQUE") {
    nextStep = "NEGOTIATION";
  } else if (state.step === "NEGOTIATION") {
    nextRounds = Math.max(0, state.roundsLeft - 1);
    if (choice.id === "fair_close" || nextRounds <= 0) {
      nextStep = "DECISION";
    }
  }

  const nextState = {
    ...state,
    step: nextStep,
    trustScore: nextTrust,
    persuasionScore: nextPersuasion,
    offeredRoyalty: nextRoyalty,
    offeredAdvance: nextAdvance,
    offeredPrintRun: nextPrintRun,
    promoSupportGranted: nextPromo,
    roundsLeft: nextRounds,
    transcript: [
      ...state.transcript,
      {
        speaker: writerName || "Yazar",
        text: choice.spokenText || choice.label,
        isEditor: false,
        toneTag: choice.toneTag || ""
      },
      {
        speaker: state.house.editorName,
        text: choice.editorReply || "Notlarımı aldım.",
        isEditor: true,
        toneTag: nextStep === "DECISION" ? "Karar" : ""
      }
    ]
  };

  nextState.currentChoices =
    nextStep === "DECISION"
      ? []
      : buildChoicesForStep(nextStep, state.house, nextState);

  return nextState;
}

export function finalizeMeetingDecision(state, manuscript) {
  const avgScore = Math.round(state.trustScore * 0.55 + state.persuasionScore * 0.45);
  const quality = manuscript ? manuscript.quality : 0;
  const minQ = state.house.minQuality;

  let decision = "REJECTED";
  let reply = "";

  if (!manuscript) {
    decision = "REJECTED";
    reply =
      "Sohbetimiz çok keyifliydi ancak sözleşme imzalayabilmemiz için Yazı Masası'ndan bir kitap taslağı oluşturmanız gerekiyor.";
  } else if (avgScore >= 52 && quality >= minQ - 8) {
    decision = "ACCEPTED";
    reply = `Tebrikler! Yayın kurulumuz “${manuscript.title}” için sözleşmeyi onayladı. %${state.offeredRoyalty} telif, ${state.offeredAdvance.toLocaleString("tr-TR")} ₺ avans ve ${state.offeredPrintRun} adet ilk baskıyla ${state.offeredContractYears} yıllık anlaşma hayırlı olsun!`;
  } else if (avgScore >= 40 || quality >= minQ - 16) {
    decision = "REVISION";
    reply = `Dosyanızda güçlü bir ışık görüyoruz ancak ${state.house.name} standardı için kısa bir revizyon rica ediyoruz. Metni Yazı Masası'nda biraz daha zenginleştirip yeniden randevu alın!`;
  } else {
    decision = "REJECTED";
    reply = `Şu anki yayın takvimimize ve kalite eşiğimize (${minQ}) henüz tam oturmuyor. Ancak pes etmeyin; Sahaflar & Kütüphane'de yazarak kalite puanınızı artırabilirsiniz.`;
  }

  return {
    ...state,
    step: "DECISION",
    decision,
    currentChoices: [],
    transcript: [
      ...state.transcript,
      {
        speaker: state.house.editorName,
        text: reply,
        isEditor: true,
        toneTag:
          decision === "ACCEPTED"
            ? "Onaylandı"
            : decision === "REVISION"
            ? "Revizyon"
            : "Ret"
      }
    ]
  };
}
