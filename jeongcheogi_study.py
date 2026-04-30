import json
import random
from datetime import datetime
from pathlib import Path


DATA_FILE = Path("wrong_answers.json")

QUESTIONS = [
    {
        "id": 1,
        "category": "소프트웨어 설계",
        "question": "애자일 방법론의 핵심 가치는 무엇인가?",
        "choices": [
            "프로세스와 도구 우선",
            "문서화 우선",
            "개인과 상호작용 우선",
            "계약 협상 우선",
        ],
        "answer": 3,
        "explanation": "애자일 선언은 개인과 상호작용을 프로세스와 도구보다 더 가치 있게 본다.",
    },
    {
        "id": 2,
        "category": "데이터베이스",
        "question": "정규화의 목적으로 가장 알맞은 것은?",
        "choices": [
            "데이터 중복 최소화",
            "조회 속도 무조건 향상",
            "테이블 수 최소화",
            "트랜잭션 제거",
        ],
        "answer": 1,
        "explanation": "정규화는 중복을 줄이고 갱신 이상을 방지하기 위한 과정이다.",
    },
    {
        "id": 3,
        "category": "프로그래밍 언어 활용",
        "question": "객체지향의 4대 특성에 해당하지 않는 것은?",
        "choices": ["캡슐화", "상속", "다형성", "병렬성"],
        "answer": 4,
        "explanation": "객체지향 4대 특성은 캡슐화, 상속, 다형성, 추상화이다.",
    },
    {
        "id": 4,
        "category": "정보시스템 구축관리",
        "question": "형상 관리 도구로 보기 어려운 것은?",
        "choices": ["Git", "SVN", "Jenkins", "Mercurial"],
        "answer": 3,
        "explanation": "Jenkins는 CI/CD 자동화 도구이며 형상관리 저장소 도구와 성격이 다르다.",
    },
    {
        "id": 5,
        "category": "운영체제",
        "question": "교착상태(Deadlock)의 필요 조건이 아닌 것은?",
        "choices": ["상호 배제", "점유와 대기", "비선점", "선입선출"],
        "answer": 4,
        "explanation": "교착상태 필요 조건은 상호 배제, 점유와 대기, 비선점, 환형 대기이다.",
    },
    {
        "id": 6,
        "category": "네트워크",
        "question": "TCP/IP 계층에서 IP 프로토콜이 동작하는 계층은?",
        "choices": ["응용 계층", "전송 계층", "인터넷 계층", "네트워크 접근 계층"],
        "answer": 3,
        "explanation": "IP는 인터넷 계층에서 동작한다.",
    },
]


def load_wrong_answers():
    if not DATA_FILE.exists():
        return []
    try:
        with DATA_FILE.open("r", encoding="utf-8") as f:
            data = json.load(f)
            if isinstance(data, list):
                return data
    except (json.JSONDecodeError, OSError):
        pass
    return []


def save_wrong_answers(items):
    with DATA_FILE.open("w", encoding="utf-8") as f:
        json.dump(items, f, ensure_ascii=False, indent=2)


def ask_question(q):
    print("\n" + "=" * 50)
    print(f"[{q['category']}]")
    print(q["question"])
    for idx, choice in enumerate(q["choices"], start=1):
        print(f"{idx}. {choice}")

    while True:
        raw = input("정답 번호를 입력하세요 (1-4): ").strip()
        if raw in {"1", "2", "3", "4"}:
            selected = int(raw)
            break
        print("1~4 사이 숫자를 입력해주세요.")

    is_correct = selected == q["answer"]
    if is_correct:
        print("정답입니다!")
    else:
        correct_text = q["choices"][q["answer"] - 1]
        print(f"오답입니다. 정답: {q['answer']}번 ({correct_text})")
    print(f"해설: {q['explanation']}")
    return is_correct


def run_quiz():
    print("\n[랜덤 5문제 테스트 시작]")
    pool = QUESTIONS[:]
    random.shuffle(pool)
    selected = pool[:5] if len(pool) >= 5 else pool

    wrong_log = load_wrong_answers()
    score = 0

    for q in selected:
        if ask_question(q):
            score += 1
        else:
            wrong_log.append(
                {
                    "question_id": q["id"],
                    "category": q["category"],
                    "question": q["question"],
                    "timestamp": datetime.now().strftime("%Y-%m-%d %H:%M:%S"),
                }
            )

    save_wrong_answers(wrong_log)
    print("\n" + "-" * 50)
    print(f"점수: {score}/{len(selected)}")
    print("-" * 50)


def review_wrong_answers():
    wrong_log = load_wrong_answers()
    if not wrong_log:
        print("\n오답 기록이 없습니다. 잘하고 있어요!")
        return

    print(f"\n총 오답 기록: {len(wrong_log)}개")
    for idx, item in enumerate(wrong_log[-20:], start=1):
        print(
            f"{idx}. [{item.get('timestamp', '-')}] "
            f"{item.get('category', '-')}: {item.get('question', '-')}"
        )

    while True:
        choice = input("\n오답 기록을 초기화할까요? (y/n): ").strip().lower()
        if choice in {"y", "n"}:
            break
        print("y 또는 n 을 입력해주세요.")

    if choice == "y":
        save_wrong_answers([])
        print("오답 기록을 초기화했습니다.")
    else:
        print("오답 기록을 유지합니다.")


def show_menu():
    print("\n" + "=" * 50)
    print("정처기(정보처리기사) 학습 프로그램")
    print("1. 랜덤 5문제 풀기")
    print("2. 오답 노트 보기")
    print("3. 종료")
    print("=" * 50)


def main():
    print("정처기 공부를 시작합니다.")
    while True:
        show_menu()
        choice = input("메뉴 번호를 선택하세요: ").strip()
        if choice == "1":
            run_quiz()
        elif choice == "2":
            review_wrong_answers()
        elif choice == "3":
            print("학습을 종료합니다. 수고했어요!")
            break
        else:
            print("올바른 메뉴 번호를 입력해주세요.")


if __name__ == "__main__":
    main()
