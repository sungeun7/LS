import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class JeongcheogiStudyApp extends JFrame {
    private static final int BASE_PER_CATEGORY = 20;
    private static final int TARGET_PER_CATEGORY = 20;
    private static final int RECENT_HISTORY_LIMIT = 100;

    private static final Path WRONG_NOTE_FILE = Paths.get("wrong_answers.txt");
    private static final Path CHALLENGE_RECORD_FILE = Paths.get("challenge_best_record.txt");
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final List<Integer> recentAskedIds = new ArrayList<>();
    private final Set<Integer> remainingQuestionIds = new HashSet<>();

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

    public JeongcheogiStudyApp() {
        setTitle("정처기 학습 앱");
        setSize(460, 260);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
    }

    private Question makeQuestion(int id, String category, int idx) {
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

    private List<Question> ensureQuestionsPerCategory(List<Question> baseQuestions, int targetPerCategory) {
        Map<String, List<Question>> grouped = new LinkedHashMap<>();
        for (Question q : baseQuestions) grouped.computeIfAbsent(q.category, k -> new ArrayList<>()).add(q);
        List<Question> out = new ArrayList<>(baseQuestions);
        for (Map.Entry<String, List<Question>> e : grouped.entrySet()) {
            if (e.getValue().size() > targetPerCategory) {
                out.removeIf(q -> q.category.equals(e.getKey()));
                out.addAll(e.getValue().subList(0, targetPerCategory));
            }
        }
        return out;
    }

    private List<Question> getQuestions() {
        List<Question> base = new ArrayList<>();
        int id = 1;
        for (int i = 1; i <= 20; i++) base.add(makeQuestion(id++, "소프트웨어 설계", i));
        for (int i = 1; i <= 20; i++) base.add(makeQuestion(id++, "데이터베이스", i));
        for (int i = 1; i <= 20; i++) base.add(makeQuestion(id++, "운영체제", i));
        for (int i = 1; i <= 20; i++) base.add(makeQuestion(id++, "네트워크", i));
        for (int i = 1; i <= 20; i++) base.add(makeQuestion(id++, "보안", i));
        List<Question> baseExpanded = ensureQuestionsPerCategory(base, BASE_PER_CATEGORY);
        return ensureQuestionsPerCategory(baseExpanded, TARGET_PER_CATEGORY);
    }

    private boolean askQuestionDialog(Question q) {
        List<String> shuffled = new ArrayList<>(q.choices);
        String correct = q.choices.get(q.answer - 1);
        Collections.shuffle(shuffled);
        int ans = shuffled.indexOf(correct) + 1;
        StringBuilder msg = new StringBuilder("[" + q.category + "]\n" + q.text + "\n\n");
        for (int i = 0; i < shuffled.size(); i++) msg.append(i + 1).append(". ").append(shuffled.get(i)).append("\n");
        String in = JOptionPane.showInputDialog(this, msg + "\n정답(1-4):");
        if (in == null) return false;
        int selected;
        try {
            selected = Integer.parseInt(in.trim());
        } catch (Exception e) {
            return false;
        }
        if (selected == ans) {
            JOptionPane.showMessageDialog(this, "정답\n" + q.explanation);
            return true;
        }
        JOptionPane.showMessageDialog(this, "오답. 정답: " + ans + " (" + correct + ")\n" + q.explanation);
        return false;
    }

    private void runQuiz() {
        List<Question> all = getQuestions();
        List<Question> q = pickWithoutRepeatCycle(all, Math.min(5, all.size()));
        int score = 0;
        for (Question qq : q) {
            addRecentQuestionId(qq.id);
            if (askQuestionDialog(qq)) score++;
            else addWrongNote(qq);
        }
        JOptionPane.showMessageDialog(this, "점수: " + score + "/" + q.size());
    }

    private List<String> loadWrongNotes() {
        try {
            return Files.exists(WRONG_NOTE_FILE) ? new ArrayList<>(Files.readAllLines(WRONG_NOTE_FILE, StandardCharsets.UTF_8)) : new ArrayList<>();
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    private void saveWrongNotes(List<String> notes) {
        try {
            Files.write(WRONG_NOTE_FILE, notes, StandardCharsets.UTF_8);
        } catch (Exception ignored) {
        }
    }

    private void addWrongNote(Question q) {
        List<String> notes = loadWrongNotes();
        notes.add("[" + LocalDateTime.now().format(TIME_FORMAT) + "] " + q.category + " | Q" + q.id + " | " + q.text);
        saveWrongNotes(notes);
    }

    private void addRecentQuestionId(int id) {
        recentAskedIds.add(id);
        if (recentAskedIds.size() > RECENT_HISTORY_LIMIT) recentAskedIds.remove(0);
    }

    private List<Question> orderQuestionsAvoidRecent(List<Question> source) {
        Set<Integer> recentSet = new HashSet<>(recentAskedIds);
        List<Question> fresh = new ArrayList<>();
        List<Question> fallback = new ArrayList<>();
        for (Question q : source) {
            if (recentSet.contains(q.id)) fallback.add(q);
            else fresh.add(q);
        }
        Collections.shuffle(fresh);
        Collections.shuffle(fallback);
        fresh.addAll(fallback);
        return fresh;
    }

    private List<Question> pickWithoutRepeatCycle(List<Question> source, int limit) {
        if (source.isEmpty()) return source;
        Set<Integer> allIds = new HashSet<>();
        for (Question q : source) allIds.add(q.id);
        if (remainingQuestionIds.isEmpty()) remainingQuestionIds.addAll(allIds);
        else {
            remainingQuestionIds.retainAll(allIds);
            if (remainingQuestionIds.isEmpty()) remainingQuestionIds.addAll(allIds);
        }
        List<Question> ordered = orderQuestionsAvoidRecent(source);
        List<Question> picked = new ArrayList<>();
        for (Question q : ordered) {
            if (remainingQuestionIds.contains(q.id)) {
                picked.add(q);
                if (picked.size() >= limit) break;
            }
        }
        for (Question q : picked) remainingQuestionIds.remove(q.id);
        return picked;
    }

    private Set<Integer> extractWrongIds(List<String> notes) {
        Set<Integer> ids = new HashSet<>();
        for (String n : notes) {
            Matcher m = Pattern.compile("Q(\\d+)").matcher(n);
            if (m.find()) ids.add(Integer.parseInt(m.group(1)));
        }
        return ids;
    }

    private void retryWrongQuestions() {
        List<String> notes = loadWrongNotes();
        if (notes.isEmpty()) {
            JOptionPane.showMessageDialog(this, "오답노트 없음");
            return;
        }
        Set<Integer> ids = extractWrongIds(notes);
        List<Question> wrong = new ArrayList<>();
        for (Question q : getQuestions()) if (ids.contains(q.id)) wrong.add(q);
        if (wrong.isEmpty()) return;
        Collections.shuffle(wrong);
        Set<Integer> solved = new HashSet<>();
        int score = 0;
        for (Question q : wrong) {
            addRecentQuestionId(q.id);
            if (askQuestionDialog(q)) {
                solved.add(q.id);
                score++;
            }
        }
        List<String> kept = new ArrayList<>();
        for (String n : notes) {
            Matcher m = Pattern.compile("Q(\\d+)").matcher(n);
            if (m.find() && solved.contains(Integer.parseInt(m.group(1)))) continue;
            kept.add(n);
        }
        saveWrongNotes(kept);
        JOptionPane.showMessageDialog(this, "오답 재풀이: " + score + "/" + wrong.size());
    }

    private int loadBest() {
        try {
            if (!Files.exists(CHALLENGE_RECORD_FILE)) return 0;
            String s = Files.readString(CHALLENGE_RECORD_FILE, StandardCharsets.UTF_8).trim();
            return s.isEmpty() ? 0 : Integer.parseInt(s);
        } catch (Exception e) {
            return 0;
        }
    }

    private void saveBest(int v) {
        try {
            Files.writeString(CHALLENGE_RECORD_FILE, String.valueOf(v), StandardCharsets.UTF_8);
        } catch (Exception ignored) {
        }
    }

    private void runChallengeMode() {
        List<Question> all = getQuestions();
        List<Question> q = pickWithoutRepeatCycle(all, all.size());
        int streak = 0;
        for (Question qq : q) {
            addRecentQuestionId(qq.id);
            if (askQuestionDialog(qq)) streak++;
            else {
                addWrongNote(qq);
                break;
            }
        }
        int best = loadBest();
        if (streak > best) {
            best = streak;
            saveBest(best);
        }
        JOptionPane.showMessageDialog(this, "이번 기록: " + streak + "\n최고 기록: " + best);
    }

    private void menuLoop() {
        while (true) {
            String[] opts = {"랜덤 5", "오답 재풀이", "도전자", "종료"};
            int s = JOptionPane.showOptionDialog(this, "정처기 학습 앱", "메뉴",
                    JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, opts, opts[0]);
            if (s == 0) runQuiz();
            else if (s == 1) retryWrongQuestions();
            else if (s == 2) runChallengeMode();
            else break;
        }
        dispose();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JeongcheogiStudyApp app = new JeongcheogiStudyApp();
            app.setVisible(true);
            app.menuLoop();
        });
    }
}
