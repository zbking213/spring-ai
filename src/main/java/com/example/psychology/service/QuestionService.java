package com.example.psychology.service;

import com.example.psychology.model.Option;
import com.example.psychology.model.Question;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@Service
public class QuestionService {
    private final List<Question> questions;

    public QuestionService() {
        List<Question> seed = new ArrayList<Question>();
        seed.add(q(1, "遇到新的挑战时，你通常会怎么做？", "先观察再行动", "马上尝试起来", "找人一起商量"));
        seed.add(q(2, "你更喜欢哪种周末安排？", "安静休息，恢复能量", "出去探索新鲜地方", "和朋友聚会聊天"));
        seed.add(q(3, "当计划被打乱时，你的第一反应是？", "重新整理优先级", "顺势看看新机会", "先确认大家的状态"));
        seed.add(q(4, "做重要决定时，你更依赖什么？", "事实和逻辑", "直觉和灵感", "关系和影响"));
        seed.add(q(5, "别人给你反馈时，你更在意？", "是否具体可执行", "是否能激发我改变", "对方的语气和善意"));
        seed.add(q(6, "团队合作中你常扮演什么角色？", "规划节奏的人", "提出点子的人", "照顾氛围的人"));
        seed.add(q(7, "压力很大时，你倾向于？", "拆成小任务逐个处理", "换个环境找突破", "和信任的人聊聊"));
        seed.add(q(8, "你对未知事物的态度更接近？", "谨慎了解后再靠近", "好奇，愿意先试试", "看身边人体验如何"));
        seed.add(q(9, "你觉得自己的优势更像？", "稳定可靠", "灵活有创意", "共情和连接"));
        seed.add(q(10, "如果要给自己一个关键词，你会选？", "秩序", "探索", "温度"));
        this.questions = Collections.unmodifiableList(seed);
    }

    public List<Question> getQuestions() {
        return questions;
    }

    public Question findQuestion(int id) {
        for (Question question : questions) {
            if (question.getId() == id) {
                return question;
            }
        }
        return null;
    }

    public Option findOption(int questionId, String optionKey) {
        Question question = findQuestion(questionId);
        if (question == null || optionKey == null) {
            return null;
        }
        for (Option option : question.getOptions()) {
            if (optionKey.equalsIgnoreCase(option.getKey())) {
                return option;
            }
        }
        return null;
    }

    private Question q(int id, String title, String a, String b, String c) {
        return new Question(id, title, Arrays.asList(
                new Option("A", a, 1),
                new Option("B", b, 2),
                new Option("C", c, 3)
        ));
    }
}
