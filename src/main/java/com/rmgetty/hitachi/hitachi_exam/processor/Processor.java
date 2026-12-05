package com.rmgetty.hitachi.hitachi_exam.processor;

public interface Processor<T, R> {

    R process(T command);
}
