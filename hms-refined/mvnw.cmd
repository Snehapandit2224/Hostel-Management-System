@REM ============================================================================
@REM Licensed to the Apache Software Foundation (ASF)
@REM ============================================================================

@echo off
setlocal enabledelayedexpansion

set ERROR_CODE=0

:arg_loop
if "%~1"=="" goto arg_done
set "WRAPPER_ARGS=%WRAPPER_ARGS% %~1"
shift
goto arg_loop

:arg_done
@REM Execute Maven
if exist "mvn.cmd" (
    call mvn.cmd %WRAPPER_ARGS%
) else (
    mvn %WRAPPER_ARGS%
)
set ERROR_CODE=%ERRORLEVEL%

:end
exit /B %ERROR_CODE%
