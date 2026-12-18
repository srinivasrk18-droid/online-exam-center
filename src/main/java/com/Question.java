
package com.exam;

public class Question {

    private int id;
    private String question;
    private String[] options;
    private int answer;

    public Question(int id, String question,
                    String[] options, int answer) {
        this.id = id;
        this.question = question;
        this.options = options;
        this.answer = answer;
    }

    public int getId() {
        return id;
    }

    public String getQuestion() {
        return question;
    }

    public String[] getOptions() {
        return options;
    }

    public int getAnswer() {
        return answer;
    }
}
