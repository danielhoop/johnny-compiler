package ch.danielhoop.johnnyCompiler;

import java.util.HashMap;

class CmdTranslator {
	private HashMap<String, String> allCmd;
	private boolean outputMakroCodesNotStrings;
	
	public CmdTranslator(String fileName, boolean outputMakroCodesNotStrings){
		FileReadWriteUtils fileReader = new FileReadWriteUtils(fileName);
		this.allCmd = fileReader.readFile(new HashMap<String,String>(), "\n", "=");
		this.outputMakroCodesNotStrings = outputMakroCodesNotStrings;
	}
	
	private String get(String cmd, boolean outputMakroCodesNotStrings){
		if(!outputMakroCodesNotStrings) {
			return cmd;
		}
		if(!allCmd.containsKey(cmd)){
			System.out.println("*** command " + cmd + " is not available!");
			System.exit(1);
		}
		return allCmd.get(cmd);
	}
	
	public String get(String cmd){
		return get(cmd, this.outputMakroCodesNotStrings);
	}
}
