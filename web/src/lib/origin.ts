/**
 * 출신지 — Sumo-API 의 출신지 원문('Aomori-ken, Hirosaki-shi', 'Mongolia, Ulaanbaatar')을
 * 나라·도도부현으로 나누고, 아홉 언어 이름을 붙인다.
 * 出身地 — Sumo-API の出身地原文を国・都道府県に分け、九言語の名前を付ける。
 *
 * 도시 이름은 로마자만 있으므로, 로마자를 쓰는 언어(영어·프랑스어·스페인어·독일어)에서만 덧붙인다.
 * 市町村名はローマ字しかないので、ローマ字を使う言語（英・仏・西・独）でだけ添える。
 */
import type { Lang } from "./i18n";

/** 이름 아홉 개 — LANGS 순서 [ko, ja, en, fr, es, de, zh, mn, uk] / 名前九つ — LANGS の順 */
type Names9 = [string, string, string, string, string, string, string, string, string];
const ORDER: Lang[] = ["ko", "ja", "en", "fr", "es", "de", "zh", "mn", "uk"];

export type Region = { id: string; names: Names9 };
export type Place = {
  /** 주소에 쓰는 이름 (/ko/origin/aomori/) / アドレスに使う名前 */
  slug: string;
  kind: "pref" | "country";
  /** 지방 (나라는 'abroad') / 地方（国は 'abroad'） */
  region: string;
  names: Names9;
  /** 원문에서 이 곳을 가리키는 말 (소문자) / 原文でこの場所を指す語（小文字） */
  keys: string[];
};

export const REGIONS: Region[] = [
  { id: "hokkaido", names: ["홋카이도", "北海道", "Hokkaido", "Hokkaido", "Hokkaido", "Hokkaido", "北海道", "Хоккайдо", "Хоккайдо"] },
  { id: "tohoku", names: ["도호쿠", "東北", "Tohoku", "Tohoku", "Tohoku", "Tohoku", "東北", "Тохоку", "Тохоку"] },
  { id: "kanto", names: ["간토", "関東", "Kanto", "Kanto", "Kanto", "Kanto", "關東", "Канто", "Канто"] },
  { id: "chubu", names: ["주부", "中部", "Chubu", "Chubu", "Chubu", "Chubu", "中部", "Чубу", "Тюбу"] },
  { id: "kinki", names: ["긴키", "近畿", "Kinki (Kansai)", "Kinki (Kansai)", "Kinki (Kansai)", "Kinki (Kansai)", "近畿", "Кинки (Кансай)", "Кінкі (Кансай)"] },
  { id: "chugoku", names: ["주고쿠", "中国", "Chugoku", "Chugoku", "Chugoku", "Chugoku", "中國地方", "Чугоку", "Тюґоку"] },
  { id: "shikoku", names: ["시코쿠", "四国", "Shikoku", "Shikoku", "Shikoku", "Shikoku", "四國", "Шикоку", "Сікоку"] },
  { id: "kyushu", names: ["규슈·오키나와", "九州・沖縄", "Kyushu & Okinawa", "Kyushu et Okinawa", "Kyushu y Okinawa", "Kyushu und Okinawa", "九州・沖繩", "Кюүшү, Окинава", "Кюсю та Окінава"] },
  { id: "abroad", names: ["해외", "海外", "Outside Japan", "Hors du Japon", "Fuera de Japón", "Außerhalb Japans", "海外", "Гадаад улс", "За межами Японії"] },
];

/** 도도부현 [slug, 지방, ko, ja, en, zh, mn, uk] — 프랑스어·스페인어·독일어는 영어(로마자)에서 / 仏西独は英語から */
const PREFS: [string, string, string, string, string, string, string, string][] = [
  ["hokkaido", "hokkaido", "홋카이도", "北海道", "Hokkaido", "北海道", "Хоккайдо", "Хоккайдо"],
  ["aomori", "tohoku", "아오모리현", "青森県", "Aomori", "青森縣", "Аомори", "Аоморі"],
  ["iwate", "tohoku", "이와테현", "岩手県", "Iwate", "岩手縣", "Ивате", "Івате"],
  ["miyagi", "tohoku", "미야기현", "宮城県", "Miyagi", "宮城縣", "Мияги", "Міяґі"],
  ["akita", "tohoku", "아키타현", "秋田県", "Akita", "秋田縣", "Акита", "Акіта"],
  ["yamagata", "tohoku", "야마가타현", "山形県", "Yamagata", "山形縣", "Ямагата", "Ямаґата"],
  ["fukushima", "tohoku", "후쿠시마현", "福島県", "Fukushima", "福島縣", "Фукушима", "Фукусіма"],
  ["ibaraki", "kanto", "이바라키현", "茨城県", "Ibaraki", "茨城縣", "Ибараки", "Ібаракі"],
  ["tochigi", "kanto", "도치기현", "栃木県", "Tochigi", "栃木縣", "Точиги", "Тотіґі"],
  ["gunma", "kanto", "군마현", "群馬県", "Gunma", "群馬縣", "Гунма", "Ґумма"],
  ["saitama", "kanto", "사이타마현", "埼玉県", "Saitama", "埼玉縣", "Сайтама", "Сайтама"],
  ["chiba", "kanto", "지바현", "千葉県", "Chiba", "千葉縣", "Чиба", "Тіба"],
  ["tokyo", "kanto", "도쿄도", "東京都", "Tokyo", "東京都", "Токио", "Токіо"],
  ["kanagawa", "kanto", "가나가와현", "神奈川県", "Kanagawa", "神奈川縣", "Канагава", "Канаґава"],
  ["niigata", "chubu", "니가타현", "新潟県", "Niigata", "新潟縣", "Ниигата", "Ніїґата"],
  ["toyama", "chubu", "도야마현", "富山県", "Toyama", "富山縣", "Тояма", "Тояма"],
  ["ishikawa", "chubu", "이시카와현", "石川県", "Ishikawa", "石川縣", "Ишикава", "Ісікава"],
  ["fukui", "chubu", "후쿠이현", "福井県", "Fukui", "福井縣", "Фукуи", "Фукуї"],
  ["yamanashi", "chubu", "야마나시현", "山梨県", "Yamanashi", "山梨縣", "Яманаши", "Яманасі"],
  ["nagano", "chubu", "나가노현", "長野県", "Nagano", "長野縣", "Нагано", "Наґано"],
  ["gifu", "chubu", "기후현", "岐阜県", "Gifu", "岐阜縣", "Гифу", "Ґіфу"],
  ["shizuoka", "chubu", "시즈오카현", "静岡県", "Shizuoka", "靜岡縣", "Шизуока", "Сідзуока"],
  ["aichi", "chubu", "아이치현", "愛知県", "Aichi", "愛知縣", "Айчи", "Айті"],
  ["mie", "kinki", "미에현", "三重県", "Mie", "三重縣", "Миэ", "Міе"],
  ["shiga", "kinki", "시가현", "滋賀県", "Shiga", "滋賀縣", "Шига", "Сіґа"],
  ["kyoto", "kinki", "교토부", "京都府", "Kyoto", "京都府", "Киото", "Кіото"],
  ["osaka", "kinki", "오사카부", "大阪府", "Osaka", "大阪府", "Осака", "Осака"],
  ["hyogo", "kinki", "효고현", "兵庫県", "Hyogo", "兵庫縣", "Хёго", "Хьоґо"],
  ["nara", "kinki", "나라현", "奈良県", "Nara", "奈良縣", "Нара", "Нара"],
  ["wakayama", "kinki", "와카야마현", "和歌山県", "Wakayama", "和歌山縣", "Вакаяма", "Вакаяма"],
  ["tottori", "chugoku", "돗토리현", "鳥取県", "Tottori", "鳥取縣", "Тоттори", "Тотторі"],
  ["shimane", "chugoku", "시마네현", "島根県", "Shimane", "島根縣", "Шимане", "Сімане"],
  ["okayama", "chugoku", "오카야마현", "岡山県", "Okayama", "岡山縣", "Окаяма", "Окаяма"],
  ["hiroshima", "chugoku", "히로시마현", "広島県", "Hiroshima", "廣島縣", "Хирошима", "Хіросіма"],
  ["yamaguchi", "chugoku", "야마구치현", "山口県", "Yamaguchi", "山口縣", "Ямагучи", "Ямаґуті"],
  ["tokushima", "shikoku", "도쿠시마현", "徳島県", "Tokushima", "德島縣", "Токушима", "Токусіма"],
  ["kagawa", "shikoku", "가가와현", "香川県", "Kagawa", "香川縣", "Кагава", "Каґава"],
  ["ehime", "shikoku", "에히메현", "愛媛県", "Ehime", "愛媛縣", "Эхимэ", "Ехіме"],
  ["kochi", "shikoku", "고치현", "高知県", "Kochi", "高知縣", "Кочи", "Коті"],
  ["fukuoka", "kyushu", "후쿠오카현", "福岡県", "Fukuoka", "福岡縣", "Фукуока", "Фукуока"],
  ["saga", "kyushu", "사가현", "佐賀県", "Saga", "佐賀縣", "Сага", "Саґа"],
  ["nagasaki", "kyushu", "나가사키현", "長崎県", "Nagasaki", "長崎縣", "Нагасаки", "Наґасакі"],
  ["kumamoto", "kyushu", "구마모토현", "熊本県", "Kumamoto", "熊本縣", "Кумамото", "Кумамото"],
  ["oita", "kyushu", "오이타현", "大分県", "Oita", "大分縣", "Оита", "Ойта"],
  ["miyazaki", "kyushu", "미야자키현", "宮崎県", "Miyazaki", "宮崎縣", "Миязаки", "Міядзакі"],
  ["kagoshima", "kyushu", "가고시마현", "鹿児島県", "Kagoshima", "鹿兒島縣", "Кагошима", "Каґосіма"],
  ["okinawa", "kyushu", "오키나와현", "沖縄県", "Okinawa", "沖繩縣", "Окинава", "Окінава"],
];
/** 스페인어·독일어에서 로마자와 다르게 쓰는 이름 / スペイン語・ドイツ語でローマ字と異なる表記 */
const LATIN_FIX: Record<string, Partial<Record<"fr" | "es" | "de", string>>> = {
  tokyo: { es: "Tokio", de: "Tokio" },
  kyoto: { es: "Kioto" },
};

/** 나라 [slug, 원문 열쇠들, ko, ja, en, fr, es, de, zh, mn, uk] / 国 */
const COUNTRIES: [string, string[], ...Names9][] = [
  ["mongolia", ["mongolia"], "몽골", "モンゴル", "Mongolia", "Mongolie", "Mongolia", "Mongolei", "蒙古", "Монгол", "Монголія"],
  ["russia", ["russia"], "러시아", "ロシア", "Russia", "Russie", "Rusia", "Russland", "俄羅斯", "Орос", "Росія"],
  ["georgia", ["georgia"], "조지아", "ジョージア", "Georgia", "Géorgie", "Georgia", "Georgien", "喬治亞", "Гүрж", "Грузія"],
  ["ukraine", ["ukraine"], "우크라이나", "ウクライナ", "Ukraine", "Ukraine", "Ucrania", "Ukraine", "烏克蘭", "Украин", "Україна"],
  ["kazakhstan", ["kazakhstan"], "카자흐스탄", "カザフスタン", "Kazakhstan", "Kazakhstan", "Kazajistán", "Kasachstan", "哈薩克", "Казахстан", "Казахстан"],
  ["china", ["china"], "중국", "中国", "China", "Chine", "China", "China", "中國", "Хятад", "Китай"],
  ["korea", ["korea", "south korea"], "한국", "韓国", "South Korea", "Corée du Sud", "Corea del Sur", "Südkorea", "韓國", "Өмнөд Солонгос", "Південна Корея"],
  ["taiwan", ["taiwan"], "대만", "台湾", "Taiwan", "Taïwan", "Taiwán", "Taiwan", "臺灣", "Тайвань", "Тайвань"],
  ["philippines", ["philippines"], "필리핀", "フィリピン", "Philippines", "Philippines", "Filipinas", "Philippinen", "菲律賓", "Филиппин", "Філіппіни"],
  ["bulgaria", ["bulgaria"], "불가리아", "ブルガリア", "Bulgaria", "Bulgarie", "Bulgaria", "Bulgarien", "保加利亞", "Болгар", "Болгарія"],
  ["estonia", ["estonia"], "에스토니아", "エストニア", "Estonia", "Estonie", "Estonia", "Estland", "愛沙尼亞", "Эстони", "Естонія"],
  ["czechia", ["czech", "czech republic", "czechia"], "체코", "チェコ", "Czech Republic", "Tchéquie", "Chequia", "Tschechien", "捷克", "Чех", "Чехія"],
  ["hungary", ["hungary"], "헝가리", "ハンガリー", "Hungary", "Hongrie", "Hungría", "Ungarn", "匈牙利", "Унгар", "Угорщина"],
  ["united-kingdom", ["uk", "united kingdom", "england"], "영국", "イギリス", "United Kingdom", "Royaume-Uni", "Reino Unido", "Vereinigtes Königreich", "英國", "Их Британи", "Велика Британія"],
  ["egypt", ["egypt"], "이집트", "エジプト", "Egypt", "Égypte", "Egipto", "Ägypten", "埃及", "Египет", "Єгипет"],
  ["usa", ["u.s.a.", "usa", "america", "united states", "hawaii"], "미국", "アメリカ", "United States", "États-Unis", "Estados Unidos", "USA", "美國", "АНУ", "США"],
  ["canada", ["canada"], "캐나다", "カナダ", "Canada", "Canada", "Canadá", "Kanada", "加拿大", "Канад", "Канада"],
  ["brazil", ["brazil"], "브라질", "ブラジル", "Brazil", "Brésil", "Brasil", "Brasilien", "巴西", "Бразил", "Бразилія"],
  ["argentina", ["argentina"], "아르헨티나", "アルゼンチン", "Argentina", "Argentine", "Argentina", "Argentinien", "阿根廷", "Аргентин", "Аргентина"],
  ["tonga", ["tonga"], "통가", "トンガ", "Tonga", "Tonga", "Tonga", "Tonga", "東加", "Тонга", "Тонга"],
];

export const PLACES: Place[] = [
  ...PREFS.map(([slug, region, ko, ja, en, zh, mn, uk]): Place => ({
    slug, kind: "pref", region, keys: [slug],
    names: [ko, ja, en, LATIN_FIX[slug]?.fr ?? en, LATIN_FIX[slug]?.es ?? en, LATIN_FIX[slug]?.de ?? en, zh, mn, uk],
  })),
  ...COUNTRIES.map(([slug, keys, ...names]): Place => ({ slug, kind: "country", region: "abroad", keys, names: names as Names9 })),
];
const BY_KEY = new Map<string, Place>(PLACES.flatMap((p) => p.keys.map((k) => [k, p] as [string, Place])));
const BY_SLUG = new Map(PLACES.map((p) => [p.slug, p]));

export function placeBySlug(slug: string): Place | undefined {
  return BY_SLUG.get(slug);
}

/** 이름 아홉 개에서 그 언어 것 / 名前九つからその言語のもの */
export function name9(names: Names9, lg: Lang): string {
  return names[ORDER.indexOf(lg)] || names[2];
}

export type Origin = { place: Place | null; city: string; raw: string };

/**
 * 원문을 나눈다 / 原文を分ける
 *   'Aomori-ken, Hirosaki-shi'      → 아오모리 + Hirosaki
 *   'Osaka-fu, Osaka-shi, Ikuno-ku' → 오사카 + Osaka
 *   'Mongolia, Ulaanbaatar'         → 몽골 + Ulaanbaatar
 *   'Georgia (old)', 'Egypt - Egypt', 'Tokyo' 같은 꼴도 / のような形も
 */
export function parseShusshin(raw: unknown): Origin {
  const s = String(raw ?? "").trim();
  if (!s) return { place: null, city: "", raw: "" };
  const [head, ...rest] = s.split(",").map((x) => x.trim());
  const key = head.toLowerCase()
    .replace(/\s*\(.*\)$/, "")       // 'Georgia (old)'
    .replace(/\s+-\s+.*$/, "")       // 'Egypt - Egypt'
    .replace(/-(ken|to|fu|do)$/, "") // 'Aomori-ken'
    .trim();
  const place = BY_KEY.get(key) ?? null;
  // 'Edogawa-ku - Kyoto-fu' 처럼 두 곳이 적힌 원문은 앞의 것만 / 二か所書かれた原文は前のものだけ
  const city = (rest[0] ?? "").split(/\s+-\s+/)[0].replace(/-(shi|ku|machi|cho|mura|son|gun)$/i, "").trim();
  return { place, city, raw: s };
}

/** 도시 이름을 덧붙이는 언어 (로마자를 쓰는 언어) / 市町村名を添える言語（ローマ字を使う言語） */
const CITY_LANGS: Lang[] = ["en", "fr", "es", "de"];

/** 이 언어에서 도시 이름을 보여 주나 / この言語で市町村名を見せるか */
export function showsCity(lg: Lang): boolean {
  return CITY_LANGS.includes(lg);
}

/**
 * 화면에 보일 출신지 — '아오모리현' / '青森県' / 'Hirosaki, Aomori' / 'Ulaanbaatar, Mongolia'.
 * 어디인지 모르는 원문은 그대로. / 画面に見せる出身地 — 不明な原文はそのまま。
 */
export function originText(o: Origin, lg: Lang): string {
  if (!o.place) return o.raw;
  const nm = name9(o.place.names, lg);
  if (o.city && CITY_LANGS.includes(lg) && o.city.toLowerCase() !== o.place.slug && o.city !== nm) return `${o.city}, ${nm}`;
  return nm;
}
