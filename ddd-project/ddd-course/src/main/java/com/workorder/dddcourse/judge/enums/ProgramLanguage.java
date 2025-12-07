package com.workorder.dddcourse.judge.enums;

/**
 * 编程语言枚举
 */
public enum ProgramLanguage {
    
    CPP("C++", "cpp", "g++"),
    JAVA("Java", "java", "javac"),
    PYTHON("Python", "py", "python3"),
    JAVASCRIPT("JavaScript", "js", "node");
    
    private final String name;
    private final String extension;
    private final String compiler;
    
    ProgramLanguage(String name, String extension, String compiler) {
        this.name = name;
        this.extension = extension;
        this.compiler = compiler;
    }
    
    public String getName() {
        return name;
    }
    
    public String getExtension() {
        return extension;
    }
    
    public String getCompiler() {
        return compiler;
    }
    
    public static ProgramLanguage fromName(String name) {
        for (ProgramLanguage language : values()) {
            if (language.name.equalsIgnoreCase(name)) {
                return language;
            }
        }
        throw new IllegalArgumentException("不支持的编程语言: " + name);
    }
}
