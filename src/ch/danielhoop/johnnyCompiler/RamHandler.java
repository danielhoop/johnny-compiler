package ch.danielhoop.johnnyCompiler;

import java.util.Arrays;
import java.util.TreeMap;

class RamHandler {
	private TreeMap<String, Integer> variableToAdress;
	private TreeMap<Integer, Integer> adressToValue;
	
	private int minRamAdress, maxRamAdress;
	private int adressDigits, valueDigits, maxValue;
	
	public RamHandler(int minRamAdress, int maxRamAdress, int adressDigits, int valueDigits, int maxValue){
		if(minRamAdress >= maxRamAdress) {
			System.out.println("*** maxRamAdress must be greater than minRamAdress");
			System.exit(1);
		}
		this.variableToAdress = new TreeMap<>();
		this.adressToValue = new TreeMap<>();
		this.minRamAdress = minRamAdress;
		this.maxRamAdress = maxRamAdress;
		this.adressDigits = adressDigits;
		this.valueDigits = valueDigits;
		this.maxValue = maxValue;
	};
	
	public String getVariableAdressOrCreateNew(String variableName, int value){
		if(variableHasRamAdress(variableName)){
			System.out.println(variableName + ", adress already exists: " + toRightDigits(variableToAdress.get(variableName), adressDigits));
			return toRightDigits( variableToAdress.get(variableName), adressDigits );
		} else {
			return storeVariableValueIntoNewRamAdress(variableName, value, false);
		}
	}
	public String getVariableAdressOrCreateNew(String variableName){
		if(variableIsNumber(variableName)) return setNumberAsVariableNameAndStore(variableName);
		return getVariableAdressOrCreateNew(variableName, 0);
	}
	private String setNumberAsVariableNameAndStore(String variableName){
		checkForMaximalValue(variableName, Integer.valueOf(variableName));
		return getVariableAdressOrCreateNew( variableName, Integer.valueOf(variableName) );
	}
	public void storeValueIntoExactRamAdress(int value, int adress){
		if(adress < minRamAdress || adress > maxRamAdress){
			System.out.println("*** value cannot be stored directly into an adress that is outside the declared ram range.");
			System.exit(1);
		}
		if(ramAdressIsAlreadySet(adress)){
			System.out.println("*** value cannot be stored directly into an adress that is already used for variable allocation.");
			System.exit(1);
		}
		storeVariableValueIntoNewRamAdress(adress+"", value, true);
	}
	private String storeVariableValueIntoNewRamAdress(String variableName, int value, boolean beginAtStart){
		int adress = giveFirstAvailableAdress(beginAtStart);
		System.out.println(variableName + ", putting to new adress: " + toRightDigits(adress, adressDigits) + ", with value = " + value);
		variableToAdress.put(variableName, adress);
		adressToValue.put(adress, value);
		return toRightDigits(adress, adressDigits);
	}
	
	public String createNewAnonymVariableAdress(){
		int adress = giveFirstAvailableAdress(true); // Start at beginning in order not to cross the other ram places with permanent adresses.
		System.out.println("creating new anonymous RAM adress: " + toRightDigits(adress, adressDigits));
		adressToValue.put(adress, 0);
		return toRightDigits(adress, adressDigits);
	}
	public void removeAnonymousVariableAdress(int adress){
		if(!ramAdressBelongsToVariable(adress)){
			System.out.println("removing anonymous adress: " + adress);
			adressToValue.remove(adress);
		}
	}
	public void removeAnonymousVariableAdress(String adress){
		removeAnonymousVariableAdress(Integer.valueOf(adress));
	}
	//private int giveFirstAvailableAdress(){
	//	return giveFirstAvailableAdress(false);
	//}
	private int giveFirstAvailableAdress(boolean beginAtStart){
		if(beginAtStart){
			for(int adress=minRamAdress; adress<=maxRamAdress; adress++){
				if( !ramAdressIsAlreadySet(adress) ) {
					return adress;
				} else if (adress==maxRamAdress){
					System.out.println("*** no more RAM available for variable allocation!");
					System.exit(1);
				}
			}
		} else {
			for(int adress=maxRamAdress; adress>=minRamAdress; adress--){
				if( !ramAdressIsAlreadySet(adress) ) {
					return adress;
				} else if (adress==minRamAdress){
					System.out.println("*** no more RAM available for variable allocation!");
					System.exit(1);
				}
			}
		}
		return -1;
	}
	
	public String getRamAdress(String variableName){
		// In case that a pure number is given, it is stored into a RAM address and given back.
		if(variableIsNumber(variableName)) return setNumberAsVariableNameAndStore(variableName);
		// If a variable name is sought, it needs to be stored already!
		if(!variableHasRamAdress(variableName)){
			System.out.println("*** variable " + variableName + " was not yet instantiated!");
			System.exit(1);
		}
		return toRightDigits( variableToAdress.get(variableName), adressDigits );
	}
	
	private void checkForMaximalValue(String variableName, int value){
		if(value > maxValue){
			System.out.println("*** too large value " + variableName + " (>19999)");
			System.exit(1);
		}
	}
//	private void checkForMaximalValue(int value){
//		checkForMaximalValue("", value);
//	}
	public boolean variableIsNumber(String variableName){
		return variableName.matches("[0-9]{1,10}");
	}
	public boolean variableNameIsValid(String variableName){
		return variableName.matches("[a-zA-z][a-zA-z0-9]*");
	}
	public boolean variableHasRamAdress(String variableName){
		return variableToAdress.containsKey(variableName);
	}
	public boolean ramAdressIsAlreadySet(int adress){
		return adressToValue.containsKey(adress);
	}
	private boolean ramAdressBelongsToVariable(int adress){ 
		for(int varAdress : variableToAdress.values()){
			if(adress==varAdress) return true;
		}
		return false;
	}
//	private void setRamValue(String variableName, int value){
//	if(value > maxValue){
//		System.out.println("*** too large value " + value + "(>" + maxValue + ") trying to assign to variable " + variableName);
//		System.exit(1);
//	}
//	if(!ramAdr.containsKey(variableName)) {
//		getVariableAdressOrCreateNew(variableName, value);
//	} else {
//		System.out.println(variableName + ", assigning initial value: " + value);
//		ramVal.put(variableName, value);
//	}
//}
	
	
	
	
	public String[] convertRamToArray(){
		String[] str = new String[maxRamAdress];
		for(int i=0; i<str.length; i++){
			str[i] = toRightDigits(0, valueDigits);
		}
		System.out.println("Printing all RAM adresses."+
				"\nNote that initial values of variables are assigned in the code, not in the RAM itself. This is more accurate because within if(){}-blocks they might not be initialized at all and stay 0."+
				"\n---------------");
		for(String key : variableToAdress.keySet()){
			System.out.println("key=" + key + ", adress=" + variableToAdress.get(key) + ", initial value=" + adressToValue.get(variableToAdress.get(key)));
			str[ variableToAdress.get(key)-1 ] = toRightDigits(adressToValue.get(variableToAdress.get(key)),valueDigits);
		}
		return Arrays.copyOfRange(str, minRamAdress-1, maxRamAdress);
	}
	
//	public String[] convertRamToArray(boolean reverseOrder){
//		String[] s = convertRamToArray();
//		if(reverseOrder){
//			String temp;
//			for(int i = 0; i < s.length / 2; i++) {
//				temp = s[i];
//			    s[i] = s[s.length - i - 1];
//			    s[s.length - i - 1] = temp;
//			}
//		}
//		System.out.println("\nImportant note! Don't be confused. The ordering of the last ram object has been reversed!");
//		return s;
//	}
	
	private String toRightDigits(int i, int nDigits){
		String newString = Integer.toString(i);
		while (newString.length() < nDigits) {
			newString = "0" + newString;
		}
		return newString;
	};
	
	
}
