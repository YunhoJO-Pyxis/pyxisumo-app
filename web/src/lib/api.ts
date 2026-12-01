/**
 * Java 가 내보낸 자료의 모양(DTO)과 읽는 함수 — app/src/main/java/.../dto 와 같은 이름·같은 필드.
 * Java が書き出したデータの形（DTO）と読む関数 — Java の dto と同じ名前・同じフィールド。
 *
 * Java 의 dto 를 고치면 이 파일도 같이 고친다 / Java の dto を変えたらこのファイルも一緒に直す。
 * 파일 위치 = REST API 주소: data/api/basho/202609/banzuke.json ⇔ GET /api/basho/202609/banzuke
 */
import { read } from "./db";

/** 반즈케가 있는 대회 목록 (최신순) / 番付がある場所の一覧（新しい順） */
export interface BashoSummaryDto {
  /** 번호 / 番号 */
  id: string | null;
  /** 이름 (한국어 → 없으면 일본어·영어) / 名前（韓国語 → なければ日本語・英語） */
  name: string | null;
  /** 일본어 이름 / 日本語名 */
  nameJa: string | null;
  /** 개최지 / 開催地 */
  venue: string | null;
  /** 초일 (YYYY-MM-DD) / 初日 */
  startDate: string | null;
  /** 센슈라쿠 / 千秋楽 */
  endDate: string | null;
  /** 상태 upcoming / ongoing / finished / 状態 */
  status: string | null;
  /** 반즈케 인원 (마쿠시타 아래 포함) / 番付人数（幕下以下含む） */
  entryCount: number | null;
  /** 치른 경기 수 (승+패+휴) / 消化した取組数 */
  played: number | null;
  /** 관취 인원 / 関取の人数 */
  sekitoriCount: number | null;
}

/** 센슈라쿠 관취 대전 수와 결과가 난 수 / 千秋楽の関取の取組数と決着数 */
export interface LastDayDoneDto {
  /** 개수 / 件数 */
  n: number | null;
  /** 결과가 난 수 / 決着した数 */
  decided: number | null;
}

/** 그 대회 자료의 지문 (바뀌면 달라진다) / その場所のデータの指紋（変われば変わる） */
export interface FingerprintDto {
  /** 자료 지문 (md5) / データの指紋（md5） */
  stamp: string | null;
}

/** 사이트 전체 수록 현황 / サイト全体の収録状況 */
export interface SiteStatsDto {
  /** 선수 수 / 力士数 */
  rikishiCount: number | null;
  /** 반즈케 기록 수 / 番付記録数 */
  banzukeCount: number | null;
  /** 대전 기록 수 / 取組記録数 */
  torikumiCount: number | null;
  /** 대회 수 / 場所数 */
  bashoCount: number | null;
  /** 가장 이른 대회 / 最も古い場所 */
  firstBasho: string | null;
  /** 가장 최근 대회 / 最新の場所 */
  lastBasho: string | null;
}

/** 한 대회의 반즈케 (마쿠시타 아래까지) / 一場所の番付（幕下以下まで） */
export interface BanzukeLineDto {
  /** 서열 숫자 (작을수록 위) / 序列の数値（小さいほど上） */
  rankValue: number | null;
  /** 단 (Makuuchi …) / 段 */
  division: string | null;
  /** 지위 (Yokozuna … Numbered) / 地位 */
  rankKind: string | null;
  /** 매수 / 枚数 */
  rankNum: number | null;
  /** 동서 E / W / 東西 */
  side: string | null;
  /** 지위 원문 (API) / 地位の原文（API） */
  rankLabel: string | null;
  /** 승 / 勝 */
  wins: number | null;
  /** 패 / 敗 */
  losses: number | null;
  /** 휴 / 休 */
  absences: number | null;
  /** 승-패 점수 / 勝ち越し点 */
  net: number | null;
  /** 선수 번호 / 力士番号 */
  rikishiId: number | null;
  /** 이름 (한국어 → 없으면 일본어·영어) / 名前（韓国語 → なければ日本語・英語） */
  name: string | null;
  /** 일본어 이름 / 日本語名 */
  nameJa: string | null;
  /** 영어(로마자) 이름 / 英語（ローマ字）名 */
  nameEn: string | null;
  /** 가나 읽기 / かな読み */
  nameKana: string | null;
  /** 헤야 이름 (한국어 → …) / 部屋名（韓国語 → …） */
  heya: string | null;
  /** 헤야 일본어 이름 / 部屋の日本語名 */
  heyaJa: string | null;
  /** 헤야 영어 이름 / 部屋の英語名 */
  heyaEn: string | null;
}

/** 모든 선수의 대회별 지위·성적 (선수별, 최신 대회부터) / 全力士の場所別の地位・成績（力士別、新しい場所から） */
export interface RikishiHistoryDto {
  /** 선수 번호 / 力士番号 */
  rikishiId: number | null;
  /** 대회 번호 (YYYYMM) / 場所番号（YYYYMM） */
  bashoId: string | null;
  /** 대회 이름 / 場所名 */
  bashoName: string | null;
  /** 지위 원문 (API) / 地位の原文（API） */
  rankLabel: string | null;
  /** 서열 숫자 (작을수록 위) / 序列の数値（小さいほど上） */
  rankValue: number | null;
  /** 단 (Makuuchi …) / 段 */
  division: string | null;
  /** 승 / 勝 */
  wins: number | null;
  /** 패 / 敗 */
  losses: number | null;
  /** 휴 / 休 */
  absences: number | null;
  /** 지위 (Yokozuna … Numbered) / 地位 */
  rankKind: string | null;
  /** 매수 / 枚数 */
  rankNum: number | null;
  /** 동서 E / W / 東西 */
  side: string | null;
}

/** 마쿠시타 1~15매목이 몇 승이면 다음 대회에 쥬료였나 (지난 10년) / 幕下1〜15枚目が何勝なら翌場所十両だったか（過去10年） */
export interface PromoRateDto {
  /** 매수 / 枚数 */
  rankNum: number | null;
  /** 승 / 勝 */
  wins: number | null;
  /** 다음 대회에 쥬료 이상이었던 수 / 翌場所十両以上だった数 */
  up: number | null;
  /** 개수 / 件数 */
  n: number | null;
}

/** 대전이 들어와 있는 모든 날 / 取組が入っているすべての日 */
export interface DayNumberDto {
  /** 며칠째 (1~15) / 何日目（1〜15） */
  day: number | null;
}

/** 하루치 관취 대전 (두 선수의 그때 지위·역대 전적 포함) / 一日分の関取の取組（両力士の当時の地位・対戦成績付き） */
export interface DayBoutDto {
  /** 단 (Makuuchi …) / 段 */
  division: string | null;
  /** 그날 그 단의 경기 순서 / その日その段の取組順 */
  matchNo: number | null;
  /** 동 선수 번호 / 東の力士番号 */
  eastId: number | null;
  /** 동 선수 이름 / 東の力士名 */
  eastName: string | null;
  /** 동 선수 일본어 이름 / 東の力士の日本語名 */
  eastNameJa: string | null;
  /** 동 선수 영어 이름 / 東の力士の英語名 */
  eastNameEn: string | null;
  /** 동 선수의 그때 단 / 東の力士の当時の段 */
  eastDivision: string | null;
  /** 동 선수의 그때 지위 / 東の力士の当時の地位 */
  eastKind: string | null;
  /** 동 선수의 그때 매수 / 東の力士の当時の枚数 */
  eastNum: number | null;
  /** 동 선수의 그때 동서 / 東の力士の当時の東西 */
  eastSide: string | null;
  /** 서 선수 번호 / 西の力士番号 */
  westId: number | null;
  /** 서 선수 이름 / 西の力士名 */
  westName: string | null;
  /** 서 선수 일본어 이름 / 西の力士の日本語名 */
  westNameJa: string | null;
  /** 서 선수 영어 이름 / 西の力士の英語名 */
  westNameEn: string | null;
  /** 서 선수의 그때 단 / 西の力士の当時の段 */
  westDivision: string | null;
  /** 서 선수의 그때 지위 / 西の力士の当時の地位 */
  westKind: string | null;
  /** 서 선수의 그때 매수 / 西の力士の当時の枚数 */
  westNum: number | null;
  /** 서 선수의 그때 동서 / 西の力士の当時の東西 */
  westSide: string | null;
  /** 이긴 선수 번호 (아직이면 null) / 勝った力士の番号（未了なら null） */
  winnerId: number | null;
  /** 결정수 (한국어) / 決まり手（韓国語） */
  kimariteKo: string | null;
  /** 결정수 (일본어) / 決まり手（日本語） */
  kimariteJa: string | null;
  /** 결정수 (영어) / 決まり手（英語） */
  kimariteEn: string | null;
  /** 부전(不戦)인가 / 不戦か */
  isFusen: boolean | null;
  /** 역대 대전 수 / 通算の対戦数 */
  bouts: number | null;
  /** 동(東) 선수의 역대 승 / 東の力士の通算勝ち */
  eastWins: number | null;
  /** 서(西) 선수의 역대 승 / 西の力士の通算勝ち */
  westWins: number | null;
  /** 동 선수의 Sumo-API 번호 / 東の力士の Sumo-API 番号 */
  eastApiId: number | null;
  /** 서 선수의 Sumo-API 번호 / 西の力士の Sumo-API 番号 */
  westApiId: number | null;
}

/** 지금 반즈케 선수끼리의 대전 전부 (맞대결 검색용) / 今の番付の力士同士の取組すべて（対戦検索用） */
export interface H2hBoutDto {
  /** 대회 번호 (YYYYMM) / 場所番号（YYYYMM） */
  bashoId: string | null;
  /** 며칠째 (1~15) / 何日目（1〜15） */
  day: number | null;
  /** 동 선수 번호 / 東の力士番号 */
  eastId: number | null;
  /** 서 선수 번호 / 西の力士番号 */
  westId: number | null;
  /** 이긴 선수 번호 (아직이면 null) / 勝った力士の番号（未了なら null） */
  winnerId: number | null;
  /** 부전(不戦)인가 / 不戦か */
  isFusen: boolean | null;
  /** 결정수 코드 / 決まり手コード */
  kimarite: string | null;
  /** 결정수 (한국어) / 決まり手（韓国語） */
  kimariteKo: string | null;
  /** 결정수 (일본어) / 決まり手（日本語） */
  kimariteJa: string | null;
  /** 결정수 (영어) / 決まり手（英語） */
  kimariteEn: string | null;
  /** 동 선수의 그때 서열 숫자 / 東の力士の当時の序列の数値 */
  eastRankValue: number | null;
  /** 동 선수의 그때 지위 / 東の力士の当時の地位 */
  eastKind: string | null;
  /** 동 선수의 그때 매수 / 東の力士の当時の枚数 */
  eastNum: number | null;
  /** 동 선수의 그때 단 / 東の力士の当時の段 */
  eastDivision: string | null;
  /** 서 선수의 그때 서열 숫자 / 西の力士の当時の序列の数値 */
  westRankValue: number | null;
  /** 서 선수의 그때 지위 / 西の力士の当時の地位 */
  westKind: string | null;
  /** 서 선수의 그때 매수 / 西の力士の当時の枚数 */
  westNum: number | null;
  /** 서 선수의 그때 단 / 西の力士の当時の段 */
  westDivision: string | null;
}

/** 대전 기록이 들어 있는 범위 / 取組記録が入っている範囲 */
export interface BashoRangeDto {
  /** 가장 이른 대회 / 最も古い場所 */
  firstBasho: string | null;
  /** 가장 최근 대회 / 最新の場所 */
  lastBasho: string | null;
}

/** 한 해의 대전 (선수 페이지의 '이 대회 대전'·승패 줄 재료) / 一年分の取組（力士ページの「この場所の取組」・星取の材料） */
export interface BoutDto {
  /** 대회 번호 (YYYYMM) / 場所番号（YYYYMM） */
  bashoId: string | null;
  /** 며칠째 (1~15) / 何日目（1〜15） */
  day: number | null;
  /** 동 선수 번호 / 東の力士番号 */
  eastId: number | null;
  /** 서 선수 번호 / 西の力士番号 */
  westId: number | null;
  /** 이긴 선수 번호 (아직이면 null) / 勝った力士の番号（未了なら null） */
  winnerId: number | null;
  /** 부전(不戦)인가 / 不戦か */
  isFusen: boolean | null;
  /** 결정수 (한국어) / 決まり手（韓国語） */
  kimariteKo: string | null;
  /** 결정수 (일본어) / 決まり手（日本語） */
  kimariteJa: string | null;
  /** 결정수 (영어) / 決まり手（英語） */
  kimariteEn: string | null;
}

/** 선수마다 많이 붙은 상대 20명 (2번 이상) / 力士ごとに多く対戦した相手20人（2回以上） */
export interface OpponentDto {
  /** 선수 번호 / 力士番号 */
  rikishiId: number | null;
  /** 상대 선수 번호 / 相手の力士番号 */
  opponentId: number | null;
  /** 이름 (한국어 → 없으면 일본어·영어) / 名前（韓国語 → なければ日本語・英語） */
  name: string | null;
  /** 일본어 이름 / 日本語名 */
  nameJa: string | null;
  /** 영어(로마자) 이름 / 英語（ローマ字）名 */
  nameEn: string | null;
  /** 역대 대전 수 / 通算の対戦数 */
  bouts: number | null;
  /** 승 / 勝 */
  wins: number | null;
  /** 패 / 敗 */
  losses: number | null;
}

/** 금성 수 (마에가시라가 요코즈나를 이긴 것, 부전승 제외) / 金星の数（前頭が横綱に勝ったもの、不戦勝除く） */
export interface KinboshiDto {
  /** 선수 번호 / 力士番号 */
  rikishiId: number | null;
  /** 대회 번호 (YYYYMM) / 場所番号（YYYYMM） */
  bashoId: string | null;
  /** 수 / 数 */
  count: number | null;
}

/** 선수 페이지가 만들어지는 id (반즈케에 오른 적 있는 사람) / 力士ページが作られる id（番付に載ったことがある人） */
export interface RikishiIdDto {
  /** 번호 / 番号 */
  id: number | null;
}

/** 선수 프로필 (최고 지위·통산 성적 포함) / 力士プロフィール（最高位・通算成績付き） */
export interface RikishiProfileDto {
  /** 번호 / 番号 */
  id: number | null;
  /** 이름 (한국어 → 없으면 일본어·영어) / 名前（韓国語 → なければ日本語・英語） */
  name: string | null;
  /** 일본어 이름 / 日本語名 */
  nameJa: string | null;
  /** 영어(로마자) 이름 / 英語（ローマ字）名 */
  nameEn: string | null;
  /** 가나 읽기 / かな読み */
  nameKana: string | null;
  /** 헤야 이름 (한국어 → …) / 部屋名（韓国語 → …） */
  heya: string | null;
  /** 헤야 일본어 이름 / 部屋の日本語名 */
  heyaJa: string | null;
  /** 헤야 영어 이름 / 部屋の英語名 */
  heyaEn: string | null;
  /** 헤야 주소용 이름 / 部屋の URL 用の名前 */
  heyaSlug: string | null;
  /** 출신지 / 出身地 */
  shusshin: string | null;
  /** 키 cm / 身長 cm */
  heightCm: string | null;
  /** 몸무게 kg / 体重 kg */
  weightKg: string | null;
  /** 생년월일 / 生年月日 */
  birthDate: string | null;
  /** 첫 대회 / 初土俵の場所 */
  debutBasho: string | null;
  /** 은퇴 대회 / 引退の場所 */
  retiredBasho: string | null;
  /** 반즈케에 오른 대회 수 / 番付に載った場所数 */
  careerBasho: number | null;
  /** 최고 지위 서열 숫자 / 最高位の序列の数値 */
  bestRankValue: number | null;
  /** 최고 지위 원문 / 最高位の原文 */
  bestRankLabel: string | null;
  /** 최고 지위 / 最高位 */
  bestKind: string | null;
  /** 최고 지위 매수 / 最高位の枚数 */
  bestNum: number | null;
  /** 최고 지위 동서 / 最高位の東西 */
  bestSide: string | null;
  /** 최고 지위의 단 / 最高位の段 */
  bestDivision: string | null;
  /** 통산 승 / 通算の勝ち */
  totalWins: number | null;
  /** 통산 패 / 通算の負け */
  totalLosses: number | null;
  /** 통산 휴 / 通算の休み */
  totalAbsences: number | null;
  /** 가장 최근 대회 / 最新の場所 */
  lastBasho: string | null;
}

/** 선수마다 가장 최근 시코나 / 力士ごとの最新の四股名 */
export interface LatestShikonaDto {
  /** 선수 번호 / 力士番号 */
  rikishiId: number | null;
  /** 이름 (한국어 → 없으면 일본어·영어) / 名前（韓国語 → なければ日本語・英語） */
  name: string | null;
  /** 일본어 이름 / 日本語名 */
  nameJa: string | null;
  /** 영어(로마자) 이름 / 英語（ローマ字）名 */
  nameEn: string | null;
}

/** 한 대회의 우승·삼상 (그 대회 지위·성적 포함) / 一場所の優勝・三賞（その場所の地位・成績付き） */
export interface BashoAwardLineDto {
  /** 상 yusho / jun_yusho / shukun / kanto / gino / 賞 */
  award: string | null;
  /** 단 (Makuuchi …) / 段 */
  division: string | null;
  /** 선수 번호 / 力士番号 */
  rikishiId: number | null;
  /** 이름 (한국어 → 없으면 일본어·영어) / 名前（韓国語 → なければ日本語・英語） */
  name: string | null;
  /** 일본어 이름 / 日本語名 */
  nameJa: string | null;
  /** 영어(로마자) 이름 / 英語（ローマ字）名 */
  nameEn: string | null;
  /** 승 / 勝 */
  wins: number | null;
  /** 패 / 敗 */
  losses: number | null;
  /** 휴 / 休 */
  absences: number | null;
  /** 지위 (Yokozuna … Numbered) / 地位 */
  rankKind: string | null;
  /** 매수 / 枚数 */
  rankNum: number | null;
  /** 그 대회의 단 / その場所の段 */
  rankDivision: string | null;
}

/** 우승·삼상 전부 / 優勝・三賞すべて */
export interface AwardDto {
  /** 선수 번호 / 力士番号 */
  rikishiId: number | null;
  /** 대회 번호 (YYYYMM) / 場所番号（YYYYMM） */
  bashoId: string | null;
  /** 상 yusho / jun_yusho / shukun / kanto / gino / 賞 */
  award: string | null;
  /** 단 (Makuuchi …) / 段 */
  division: string | null;
}

/** 헤야 디렉토리 (세키토리 수·SNS) / 部屋ディレクトリ（関取数・SNS） */
export interface HeyaCardDto {
  /** 헤야 주소용 이름 / 部屋の URL 用の名前 */
  slug: string | null;
  /** 이름 (한국어 → 없으면 일본어·영어) / 名前（韓国語 → なければ日本語・英語） */
  name: string | null;
  /** 일본어 이름 / 日本語名 */
  nameJa: string | null;
  /** 영어(로마자) 이름 / 英語（ローマ字）名 */
  nameEn: string | null;
  /** YouTube 채널 / YouTube チャンネル */
  youtubeChannelId: string | null;
  /** X(트위터) 계정 / X（Twitter）アカウント */
  twitterHandle: string | null;
  /** Instagram 계정 / Instagram アカウント */
  instagram: string | null;
  /** 공식 홈페이지 / 公式サイト */
  officialUrl: string | null;
  /** 현역 소속 수 / 現役の所属数 */
  activeCount: number | null;
  /** 관취 인원 / 関取の人数 */
  sekitoriCount: number | null;
  /** 이번 반즈케에 오른 소속 수 / 今回の番付に載った所属数 */
  onBanzukeCount: number | null;
}

/** 헤야마다 지금의 세키토리 / 部屋ごとの現在の関取 */
export interface HeyaMemberDto {
  /** 헤야 주소용 이름 / 部屋の URL 用の名前 */
  slug: string | null;
  /** 선수 번호 / 力士番号 */
  rikishiId: number | null;
  /** 이름 (한국어 → 없으면 일본어·영어) / 名前（韓国語 → なければ日本語・英語） */
  name: string | null;
  /** 일본어 이름 / 日本語名 */
  nameJa: string | null;
  /** 영어(로마자) 이름 / 英語（ローマ字）名 */
  nameEn: string | null;
  /** 지위 원문 (API) / 地位の原文（API） */
  rankLabel: string | null;
  /** 서열 숫자 (작을수록 위) / 序列の数値（小さいほど上） */
  rankValue: number | null;
  /** 대회 번호 (YYYYMM) / 場所番号（YYYYMM） */
  bashoId: string | null;
  /** 지위 (Yokozuna … Numbered) / 地位 */
  rankKind: string | null;
  /** 매수 / 枚数 */
  rankNum: number | null;
  /** 동서 E / W / 東西 */
  side: string | null;
  /** 단 (Makuuchi …) / 段 */
  division: string | null;
}

/** 가장 최근의 예측 실행 / 最新の予想の実行 */
export interface PredictionRunDto {
  /** 번호 / 番号 */
  id: number | null;
  /** 예측한 대회 / 予想した場所 */
  targetBashoId: string | null;
  /** 근거로 쓴 대회 / 根拠にした場所 */
  sourceBashoId: string | null;
  /** 예측 엔진 판 / 予想エンジンの版 */
  modelVersion: string | null;
  /** 만든 날 / 作成日 */
  createdOn: string | null;
  /** 엔진 설정 (JSON 글자) / エンジン設定（JSON 文字列） */
  params: string | null;
}

/** 예측 적중률 기록 / 予想の的中率の記録 */
export interface AccuracyDto {
  /** 예측한 대회 / 予想した場所 */
  targetBashoId: string | null;
  /** 예측 엔진 판 / 予想エンジンの版 */
  modelVersion: string | null;
  /** 채점한 인원 / 採点した人数 */
  gradedCount: number | null;
  /** 완전 일치 비율 / 完全一致の割合 */
  exactRate: number | null;
  /** ±1매 이내 비율 / ±1枚以内の割合 */
  within1Rate: number | null;
  /** 평균 오차 (매) / 平均誤差（枚） */
  maeRanks: number | null;
  /** 단 일치 비율 / 段の一致割合 */
  divisionCorrect: number | null;
  /** 채점한 날 / 採点日 */
  evaluatedOn: string | null;
}

/** 예측 한 줄씩 (직전 지위·성적, 발표 뒤에는 실제 지위) / 予想一行ずつ（直前の地位・成績、発表後は実際の地位） */
export interface PredictionLineDto {
  /** 예상 지위의 서열 숫자 / 予想地位の序列の数値 */
  predRankValue: number | null;
  /** 단 (Makuuchi …) / 段 */
  division: string | null;
  /** 지위 (Yokozuna … Numbered) / 地位 */
  rankKind: string | null;
  /** 매수 / 枚数 */
  rankNum: number | null;
  /** 동서 E / W / 東西 */
  side: string | null;
  /** 확신도 0~1 / 確信度 0〜1 */
  confidence: number | null;
  /** 근거 코드 / 根拠コード */
  basis: string | null;
  /** 선수 번호 / 力士番号 */
  rikishiId: number | null;
  /** 이름 (한국어 → 없으면 일본어·영어) / 名前（韓国語 → なければ日本語・英語） */
  name: string | null;
  /** 일본어 이름 / 日本語名 */
  nameJa: string | null;
  /** 영어(로마자) 이름 / 英語（ローマ字）名 */
  nameEn: string | null;
  /** 헤야 이름 (한국어 → …) / 部屋名（韓国語 → …） */
  heya: string | null;
  /** 헤야 일본어 이름 / 部屋の日本語名 */
  heyaJa: string | null;
  /** 헤야 영어 이름 / 部屋の英語名 */
  heyaEn: string | null;
  /** 직전 대회 지위 원문 / 前場所の地位の原文 */
  prevRankLabel: string | null;
  /** 승 / 勝 */
  wins: number | null;
  /** 패 / 敗 */
  losses: number | null;
  /** 휴 / 休 */
  absences: number | null;
  /** 직전 지위 / 前場所の地位 */
  prevKind: string | null;
  /** 직전 매수 / 前場所の枚数 */
  prevNum: number | null;
  /** 직전 동서 / 前場所の東西 */
  prevSide: string | null;
  /** 직전 단 / 前場所の段 */
  prevDivision: string | null;
  /** 실제 지위 (발표 전이면 null) / 実際の地位（発表前は null） */
  actKind: string | null;
  /** 실제 매수 / 実際の枚数 */
  actNum: number | null;
  /** 실제 동서 / 実際の東西 */
  actSide: string | null;
  /** 실제 단 / 実際の段 */
  actDivision: string | null;
  /** 실제 지위 원문 / 実際の地位の原文 */
  actLabel: string | null;
  /** 헤야 주소용 이름 / 部屋の URL 用の名前 */
  heyaSlug: string | null;
}

/** 최신 예측에 선수가 있는 헤야 / 最新の予想に力士がいる部屋 */
export interface HeyaSlugDto {
  /** 헤야 주소용 이름 / 部屋の URL 用の名前 */
  slug: string | null;
}

/** 결정수 이름표 (세 언어) / 決まり手の名前（三言語） */
export interface KimariteNameDto {
  /** 결정수 코드 / 決まり手コード */
  code: string | null;
  /** 한국어 이름 / 韓国語名 */
  nameKo: string | null;
  /** 일본어 이름 / 日本語名 */
  nameJa: string | null;
  /** 영어(로마자) 이름 / 英語（ローマ字）名 */
  nameEn: string | null;
}

/** 자료 읽기 — 이름은 Java 서비스의 메서드와 같다 / データの読み込み — 名前は Java サービスのメソッドと同じ */
export const Api = {
  /** 반즈케가 있는 대회 목록 (최신순) — /api/basho */
  findBashoList: (): BashoSummaryDto[] => read<BashoSummaryDto[]>(`basho`),
  /** 센슈라쿠 관취 대전 수와 결과가 난 수 — /api/basho/{bashoId}/last-day */
  findLastDayDone: (bashoId: string | number): LastDayDoneDto | null => read<LastDayDoneDto | null>(`basho/${bashoId}/last-day`),
  /** 그 대회 자료의 지문 (바뀌면 달라진다) — /api/basho/{bashoId}/fingerprint */
  findFingerprint: (bashoId: string | number): FingerprintDto | null => read<FingerprintDto | null>(`basho/${bashoId}/fingerprint`),
  /** 사이트 전체 수록 현황 — /api/site/stats */
  findSiteStats: (): SiteStatsDto | null => read<SiteStatsDto | null>(`site/stats`),
  /** 한 대회의 반즈케 (마쿠시타 아래까지) — /api/basho/{bashoId}/banzuke */
  findBanzuke: (bashoId: string | number): BanzukeLineDto[] => read<BanzukeLineDto[]>(`basho/${bashoId}/banzuke`),
  /** 한 대회의 반즈케 — 관취(마쿠우치·쥬료)만 — /api/basho/{bashoId}/banzuke/sekitori */
  findBanzukeSekitori: (bashoId: string | number): BanzukeLineDto[] => read<BanzukeLineDto[]>(`basho/${bashoId}/banzuke/sekitori`),
  /** 모든 선수의 대회별 지위·성적 (선수별, 최신 대회부터) — /api/rikishi/history */
  findAllHistory: (): RikishiHistoryDto[] => read<RikishiHistoryDto[]>(`rikishi/history`),
  /** 마쿠시타 1~15매목이 몇 승이면 다음 대회에 쥬료였나 (지난 10년) — /api/prediction/promo-rates/{lo}-{hi} */
  findPromoRates: (lo: string | number, hi: string | number): PromoRateDto[] => read<PromoRateDto[]>(`prediction/promo-rates/${lo}-${hi}`),
  /** 대전이 들어와 있는 모든 날 — /api/basho/{bashoId}/torikumi/days */
  findDays: (bashoId: string | number): DayNumberDto[] => read<DayNumberDto[]>(`basho/${bashoId}/torikumi/days`),
  /** 대전이 들어와 있는 최근 두 날 — /api/basho/{bashoId}/torikumi/recent-days */
  findRecentDays: (bashoId: string | number): DayNumberDto[] => read<DayNumberDto[]>(`basho/${bashoId}/torikumi/recent-days`),
  /** 하루치 관취 대전 (두 선수의 그때 지위·역대 전적 포함) — /api/basho/{bashoId}/torikumi/days/{day} */
  findDay: (bashoId: string | number, day: string | number): DayBoutDto[] => read<DayBoutDto[]>(`basho/${bashoId}/torikumi/days/${day}`),
  /** 지금 반즈케 선수끼리의 대전 전부 (맞대결 검색용) — /api/basho/{bashoId}/h2h */
  findH2hAmongCurrent: (bashoId: string | number): H2hBoutDto[] => read<H2hBoutDto[]>(`basho/${bashoId}/h2h`),
  /** 대전 기록이 들어 있는 범위 — /api/torikumi/range */
  findRange: (): BashoRangeDto | null => read<BashoRangeDto | null>(`torikumi/range`),
  /** 한 해의 대전 (선수 페이지의 '이 대회 대전'·승패 줄 재료) — /api/torikumi/year/{year} */
  findBoutsOfYear: (year: string | number): BoutDto[] => read<BoutDto[]>(`torikumi/year/${year}`),
  /** 선수마다 많이 붙은 상대 20명 (2번 이상) — /api/rikishi/opponents */
  findTopOpponentsAll: (): OpponentDto[] => read<OpponentDto[]>(`rikishi/opponents`),
  /** 금성 수 (마에가시라가 요코즈나를 이긴 것, 부전승 제외) — /api/rikishi/kinboshi */
  findKinboshiAll: (): KinboshiDto[] => read<KinboshiDto[]>(`rikishi/kinboshi`),
  /** 선수 페이지가 만들어지는 id (반즈케에 오른 적 있는 사람) — /api/rikishi/with-page */
  findIdsWithPage: (): RikishiIdDto[] => read<RikishiIdDto[]>(`rikishi/with-page`),
  /** 선수 프로필 (최고 지위·통산 성적 포함) — /api/rikishi/profiles */
  findProfiles: (): RikishiProfileDto[] => read<RikishiProfileDto[]>(`rikishi/profiles`),
  /** 선수마다 가장 최근 시코나 — /api/rikishi/shikona */
  findLatestAll: (): LatestShikonaDto[] => read<LatestShikonaDto[]>(`rikishi/shikona`),
  /** 한 대회의 우승·삼상 (그 대회 지위·성적 포함) — /api/basho/{bashoId}/awards */
  findForBasho: (bashoId: string | number): BashoAwardLineDto[] => read<BashoAwardLineDto[]>(`basho/${bashoId}/awards`),
  /** 우승·삼상 전부 — /api/rikishi/awards */
  findAllAwards: (): AwardDto[] => read<AwardDto[]>(`rikishi/awards`),
  /** 헤야 디렉토리 (세키토리 수·SNS) — /api/heya */
  findDirectory: (): HeyaCardDto[] => read<HeyaCardDto[]>(`heya`),
  /** 헤야마다 지금의 세키토리 — /api/heya/members */
  findSekitoriMembersAll: (): HeyaMemberDto[] => read<HeyaMemberDto[]>(`heya/members`),
  /** 가장 최근의 예측 실행 — /api/prediction/latest */
  findLatest: (): PredictionRunDto | null => read<PredictionRunDto | null>(`prediction/latest`),
  /** 예측 적중률 기록 — /api/prediction/accuracy */
  findAccuracyHistory: (): AccuracyDto[] => read<AccuracyDto[]>(`prediction/accuracy`),
  /** 예측 한 줄씩 (직전 지위·성적, 발표 뒤에는 실제 지위) — /api/prediction/{runId}/entries */
  findEntries: (runId: string | number): PredictionLineDto[] => read<PredictionLineDto[]>(`prediction/${runId}/entries`),
  /** 최신 예측에 선수가 있는 헤야 — /api/prediction/heya */
  findPredictedHeyaSlugs: (): HeyaSlugDto[] => read<HeyaSlugDto[]>(`prediction/heya`),
  /** 결정수 이름표 (세 언어) — /api/kimarite */
  findNames: (): KimariteNameDto[] => read<KimariteNameDto[]>(`kimarite`),
};
