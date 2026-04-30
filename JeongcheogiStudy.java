import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;

public class JeongcheogiStudy {
    private static final Scanner SCANNER = new Scanner(System.in);

    static class Question {
        int id;
        String category;
        String text;
        List<String> choices;
        int answer;
        String explanation;

        Question(int id, String category, String text, List<String> choices, int answer, String explanation) {
            this.id = id;
            this.category = category;
            this.text = text;
            this.choices = choices;
            this.answer = answer;
            this.explanation = explanation;
        }
    }

    private static Question makeQuestion(int id, String category, int idx) {
        String[] d = QuestionBank.get(category, idx);
        return new Question(
                id,
                category,
                d[0],
                List.of(d[1], d[2], d[3], d[4]),
                Integer.parseInt(d[5]),
                d[6]
        );
    }

    private static List<Question> getQuestions() {
        List<Question> base = new ArrayList<>();
        int id = 1;
        for (int i = 1; i <= 20; i++) base.add(makeQuestion(id++, "소프트웨어 설계", i));
        for (int i = 1; i <= 20; i++) base.add(makeQuestion(id++, "데이터베이스", i));
        for (int i = 1; i <= 20; i++) base.add(makeQuestion(id++, "운영체제", i));
        for (int i = 1; i <= 20; i++) base.add(makeQuestion(id++, "네트워크", i));
        for (int i = 1; i <= 20; i++) base.add(makeQuestion(id++, "보안", i));
        return base;
    }

    private static int readChoice(int min, int max, String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                int v = Integer.parseInt(SCANNER.nextLine().trim());
                if (v >= min && v <= max) return v;
            } catch (Exception ignored) {
            }
            System.out.println(min + " ~ " + max + " 입력");
        }
    }

    private static void runQuiz() {
        List<Question> q = getQuestions();
        Collections.shuffle(q);
        int score = 0;
        for (int i = 0; i < 5; i++) {
            Question x = q.get(i);
            List<String> c = new ArrayList<>(x.choices);
            String right = x.choices.get(x.answer - 1);
            Collections.shuffle(c);
            int ans = c.indexOf(right) + 1;
            System.out.println("\n[" + x.category + "] " + x.text);
            for (int j = 0; j < c.size(); j++) {
                System.out.println((j + 1) + ". " + c.get(j));
            }
            int in = readChoice(1, 4, "정답: ");
            if (in == ans) {
                score++;
                System.out.println("정답");
            } else {
                System.out.println("오답, 정답: " + ans);
            }
            System.out.println("해설: " + x.explanation);
        }
        System.out.println("점수: " + score + "/5");
    }

    public static void main(String[] args) {
        runQuiz();
    }
}
