package ch.danielhoop.johnnyCompiler;

class MachineCode {
	private String[] code;
	private int progCounter;
	private int adressDigits;
	
	public MachineCode(int minRamVariableAdress,  int adressDigits, int valueDigits){
		this.adressDigits = adressDigits;
		String str0 = toRightDigits("0", valueDigits);
		code = new String[minRamVariableAdress];
		for(int i=0; i<code.length; i++){
			code[i] = str0;
		}
		progCounter = 0;
	}
	
	public void addLine(String operation, int adress){
		addLine(operation, String.valueOf(adress));
	}
	public void addLine(String operation, String adress){
		testProgCounterAndDigits(adress, progCounter);
		code[progCounter] = operation + toRightDigits(adress,adressDigits);
		progCounter++;
	};
	public void writeSpecificLine(String operation, String adress, int specificProgCounter){
		testProgCounterAndDigits(adress, specificProgCounter);
		code[specificProgCounter] = operation + toRightDigits(adress,adressDigits);
	}
	
	public int getProgCounter() {
		return progCounter;
	}
	
	public String[] getFullCode(){
		return code;
	}
	
	private void testProgCounterAndDigits(String adress, int counter){
		if(counter>=code.length) {
			System.out.println("*** no more lines available for code / adress out of range!");
			System.exit(1);
		}
		if(adress.length()>adressDigits) {
			System.out.println("*** The adress digits are to numerous!");
			System.exit(1);
		}
	}
	
	private String toRightDigits(String i, int nDigits){
		while (i.length() < nDigits) {
			i = "0" + i;
		}
		return i;
	};
	
	
}
