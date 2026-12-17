package io.github.tkdudsh.disclosure_server.classifier;

import io.github.tkdudsh.disclosure_server.entity.EventType;
import io.github.tkdudsh.disclosure_server.entity.Grade;

// Why: 사전의 한 줄 = 서식 하나에 대한 규칙
public record FormRule(Grade grade, EventType eventType, JudgeBy judgeBy) { }