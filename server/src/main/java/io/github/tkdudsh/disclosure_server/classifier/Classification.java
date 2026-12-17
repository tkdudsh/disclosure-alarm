package io.github.tkdudsh.disclosure_server.classifier;

import io.github.tkdudsh.disclosure_server.entity.EventType;
import io.github.tkdudsh.disclosure_server.entity.Grade;

public record Classification(
        Grade grade,
        EventType eventType,
        JudgeBy judgeBy,     // Why: 미분류면 null
        boolean amended,
        String formKey       // Why: 미분류를 모아서 사전에 추가할 때 이 키를 그대로 쓴다
) { }