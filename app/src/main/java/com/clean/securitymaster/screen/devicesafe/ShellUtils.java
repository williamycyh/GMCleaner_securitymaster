package com.clean.securitymaster.screen.devicesafe;

import java.io.BufferedReader;
import java.io.InputStreamReader;

public class ShellUtils {

    public static class CommandResult {
        public int result;
        public String successMsg;
        public String errorMsg;

        public CommandResult(int result, String successMsg, String errorMsg) {
            this.result = result;
            this.successMsg = successMsg;
            this.errorMsg = errorMsg;
        }
    }

    public static CommandResult execCommand(String command, boolean isRoot) {
        try {
            Process process = Runtime.getRuntime().exec(isRoot ? new String[]{"su", "-c", command} : new String[]{"sh", "-c", command});
            BufferedReader successResult = new BufferedReader(new InputStreamReader(process.getInputStream()));
            BufferedReader errorResult = new BufferedReader(new InputStreamReader(process.getErrorStream()));
            StringBuilder successMsg = new StringBuilder();
            StringBuilder errorMsg = new StringBuilder();

            String line;
            while ((line = successResult.readLine()) != null) {
                successMsg.append(line).append("\n");
            }
            while ((line = errorResult.readLine()) != null) {
                errorMsg.append(line).append("\n");
            }

            int result = process.waitFor();
            return new CommandResult(result, successMsg.toString().trim(), errorMsg.toString().trim());

        } catch (Exception e) {
            return new CommandResult(-1, null, e.getMessage());
        }
    }
}

