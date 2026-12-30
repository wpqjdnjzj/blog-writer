package com.blogwriter.form;

/** 글의 분위기입니다. tone과 emoji는 AI에게 전하는 말투와 이모지 설명이고, sample은 화면에 보여 주는 예시 문장입니다. */
public enum Mood {

    MINE("내 말투로", "기대하고 갔는데 진짜 야무졌어요 ㅎㅎ ⭐",
            "해요체로 친한 이웃에게 신나서 들려주듯 써. '~했는데요', '~거든요', '~더라고요'를 번갈아 쓰고,"
                    + " 'ㅎㅎ'와 'ㅋㅋㅋ', 느낌표, 말줄임표를 곳곳에 섞어."
                    + " 글 전체에서 한두 번은 문맥에 맞는 짧은 질문으로 읽는 사람에게 말을 걸어.",
            "이모지는 글 전체에서 5개 안팎만 써. 기분이 확 드러나는 문장 끝에 하나씩만 붙이고, 중제목과 가격 목록에는 붙이지 마."),
    FRIENDLY("친근하게", "여기는 다음에 또 오려고 저장해 뒀어요 😊",
            "가까운 이웃에게 이야기하듯 편안한 해요체.", "이모지는 문단마다 하나 정도만 사용."),
    PLAIN("정보 위주로", "가격과 이용 시간부터 정리했습니다.",
            "꾸밈없는 합니다체. 정보를 먼저 쓰고 느낀 점은 짧게 덧붙임.", "이모지는 쓰지 않음."),
    CALM("잔잔한 일기처럼", "창가 자리에 앉아 천천히 한 그릇을 비웠다.",
            "혼자 쓰는 일기처럼 차분한 '~다'체. 짧은 문장으로 담담하게 씀.", "이모지는 쓰지 않음."),
    PLAYFUL("유쾌하게", "젓가락을 내려놓을 틈이 없었습니다 ㅋㅋ",
            "친한 친구에게 말하듯 재치 있는 해요체. 'ㅋㅋ'를 과하지 않게 사용.", "이모지도 과하지 않게 사용."),
    REVIEWER("꼼꼼한 리뷰로", "좋았던 점과 아쉬운 점을 나눠 적었습니다.",
            "차분한 합니다체. 평가마다 메모에 있는 근거를 붙이고, 아쉬운 점은 메모에 있을 때만 씀.", "이모지는 쓰지 않음.");

    private final String label;
    private final String sample;
    private final String tone;
    private final String emoji;

    Mood(String label, String sample, String tone, String emoji) {
        this.label = label;
        this.sample = sample;
        this.tone = tone;
        this.emoji = emoji;
    }

    public String getLabel() {
        return label;
    }

    public String getSample() {
        return sample;
    }

    public String getTone() {
        return tone;
    }

    public String getEmoji() {
        return emoji;
    }

    /** 이름이 맞는 분위기가 없으면 기본값인 MINE을 돌려줍니다. */
    public static Mood from(String name) {
        for (Mood mood : values()) {
            if (mood.name().equalsIgnoreCase(name)) {
                return mood;
            }
        }
        return MINE;
    }
}
