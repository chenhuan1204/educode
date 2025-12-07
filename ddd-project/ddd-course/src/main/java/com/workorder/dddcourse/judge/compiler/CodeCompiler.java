package com.workorder.dddcourse.judge.compiler;

import com.workorder.dddcourse.judge.enums.ProgramLanguage;
import com.workorder.dddcourse.judge.model.CompileResult;

/**
 * 代码编译器接口
 */
public interface CodeCompiler {
    
    /**
     * 编译代码
     *
     * @param code 源代码
     * @param language 编程语言
     * @param workDir 工作目录
     * @return 编译结果
     */
    CompileResult compile(String code, ProgramLanguage language, String workDir);
    
    /**
     * 是否支持该语言
     */
    boolean supports(ProgramLanguage language);
}
