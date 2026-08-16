package ch.danielhoop.johnnyCompiler;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;

public class Compiler {
	private RamHandler ram, ramAdditional;
	private MachineCode mCode;
	private CmdTranslator allCmd;
	private String prog;
	//	private String tmpVar1, tmpVar2;
	private String machineCodeFile;
	private final int maxRamAdditionalAdress; // maxRamVariableAdress
	private final int MAX_RAM_ADRESSES_JOHNNY = 1000;
	//	private ArrayList<Integer> missingJmpTrue, missingJmpFalse, missingJmpEnd;
	//	private int lineJmpTrue, lineJmpFalse, lineJmpEnd, lineJmpCondition;
	
	public Compiler(String sourceCodeFile, String machineCodeFile, String makroCodeFile,
			int minRamVariableAdress, int maxRamVariableAdress,
			int minRamAdditionalAdress, int maxRamAdditionalAdress,
			int adressDigits, int valueDigits, int maxValue,
			boolean outputMakroCodesNotStrings){

		if(minRamAdditionalAdress != maxRamVariableAdress+1){
			System.out.println("*** You must define minRamAdditionalAdress as maxRamVariableAdress+1");
			System.exit(1);
		}
		this.maxRamAdditionalAdress = maxRamAdditionalAdress;
		//this.maxRamVariableAdress = maxRamVariableAdress;
		this.machineCodeFile = machineCodeFile;	
		
		this.ram = new RamHandler(minRamVariableAdress, maxRamVariableAdress, adressDigits, valueDigits, maxValue);
		this.ramAdditional = new RamHandler(minRamAdditionalAdress, maxRamAdditionalAdress, adressDigits, valueDigits, maxValue);
		this.mCode = new MachineCode(minRamVariableAdress, adressDigits, valueDigits);
		this.allCmd = new CmdTranslator(makroCodeFile, outputMakroCodesNotStrings);
		this.prog = (new FileReadWriteUtils(sourceCodeFile)).readFile(new String());
	}

	private String calcAndSetTmpAdress(String s){
		HashMap<String,ArrayList<Integer>> missingJmpContainer = new HashMap<>();
		return calcAndSetTmpAdress(s, missingJmpContainer);
	}
	private String calcAndSetTmpAdress(String s, HashMap<String,ArrayList<Integer>> missingJmpContainer){
		if(ram.variableHasRamAdress(s) || ram.variableIsNumber(s)) return ram.getRamAdress(s); 
		calcAndKeepInAccumulator(s, missingJmpContainer);
		String adress = ram.createNewAnonymVariableAdress();
		mCode.addLine(allCmd.get("SAVE"), adress);
		return adress;
	}
	private int calcAndKeepInAccumulator(String s){
		HashMap<String,ArrayList<Integer>> missingJmpContainer = new HashMap<>();
		return calcAndKeepInAccumulator(s, missingJmpContainer);
	}
	private int calcAndKeepInAccumulator(String s, HashMap<String,ArrayList<Integer>> missingJmpContainer){
		String lhs, rhs, adrLhs, adrRhs, findSign;
		int operator0, operator1;		
		int lineJmp0, lineJmp1, lineJmpEnd, ind;
		HashMap<String, Integer> comparisonSignPlaces = findAllOperators(s, new String[]{">", ">=", "==", "<=", "<", "!="});
		boolean missingJmpExternallyGiven = false;
		
		ArrayList<Integer> missingJmp0, missingJmp1, missingJmpEnd;
		if(missingJmpContainer.size()!=3 && missingJmpContainer.size()!=0){
			System.out.println("Either give all missingJmpFalse, missingJmpTrue, missingJmpEnd or none!");
			System.exit(1);
		}
		if(missingJmpContainer.size()==3){
			missingJmpExternallyGiven = true;
			missingJmp0 = missingJmpContainer.get("missingJmpFalse");
			missingJmp1 = missingJmpContainer.get("missingJmpTrue");
			missingJmpEnd = missingJmpContainer.get("missingJmpEnd");
		} else {
			missingJmp0 = new ArrayList<>();
			missingJmp1 = new ArrayList<>();
			missingJmpEnd = new ArrayList<>();
		}
//		ArrayList<Integer> missingJmp0 = missingJmpContainer.containsKey("missingJmpFalse") ? missingJmpContainer.get("missingJmpFalse") : new ArrayList<>();
//		ArrayList<Integer> missingJmp1 = missingJmpContainer.containsKey("missingJmpTrue") ? missingJmpContainer.get("missingJmpTrue") : new ArrayList<>();
//		ArrayList<Integer> missingJmpEnd = missingJmpContainer.containsKey("missingJmpEnd") ? missingJmpContainer.get("missingJmpEnd") : new ArrayList<>();
		
		
//		if(s.equals("break")) {
//			System.out.println("*** break does not work! do not use it.");
//			System.exit(1);
//			System.out.println("break was found in the code. Setting special jumps.");
//			 // It is not allowed to set directly a missingJmp0 / missingJmpFalse here, because this function is nested deeper than compile()!!!
//			int missingJmpbreak = mCode.getProgCounter(); 
//			mCode.addLine(allCmd.get("JMP"), "9");
//			return missingJmpbreak;
//
//		} else
			// Look for assignment of value to lhs variable.
		if(findOperatorAndReportException(s, " = ", false, true) != -1) {
			findSign = " = ";
			operator0 = findOperatorAndReportException(s, findSign, false, false);
			lhs = getLHS(s, operator0);
			rhs = getRHS(s, operator0, findSign.length());
			// Assure that lhs is only a variable not a calculation, then calculate and save.
			System.out.println("= found at place " + operator0 + ". lhs=[" + lhs + "] rhs=[" + rhs + "]");
			testForSingleVariableName(lhs);
			calcAndKeepInAccumulator(rhs);
			mCode.addLine(allCmd.get("SAVE"), ram.getVariableAdressOrCreateNew(lhs));
			
		// Evaluate a comparison > >= == <= < !=
		} else if( ArrayCalculator.sum(comparisonSignPlaces.values()) != (-1)*comparisonSignPlaces.values().size() ) { //findOperatorAndReportException(s, "==", false, false) != -1) {
			ind = getIndexOfFirstNumberGreaterThanThreshold(comparisonSignPlaces.values(), -1);
			findSign = (new ArrayList<String>(comparisonSignPlaces.keySet())).get(ind) ;
			System.out.println("Comparison sign found: " + findSign + " at place " +  (new ArrayList<Integer>(comparisonSignPlaces.values())).get(ind) );
			//for(int i=0; i<comparisonSignPlaces.size(); i++){System.out.println( (new ArrayList<Integer>(comparisonSignPlaces.values())).get(i) +", ");}
			operator0 = findOperatorAndReportException(s, findSign, false, false);
			lhs = getLHS(s, operator0);
			rhs = getRHS(s, operator0, findSign.length());
			adrLhs = calcAndSetTmpAdress(lhs);
			adrRhs = calcAndSetTmpAdress(rhs);

			// Handling in case of >= or == or <=
			if(comparisonSignPlaces.get(">=") + comparisonSignPlaces.get("==") + comparisonSignPlaces.get("<=") != -3 ) {
				// lhs - rhs == 0 ?   (lhs <= rhs)?
				if(comparisonSignPlaces.get("<=") + comparisonSignPlaces.get("==") != -2 ){
					System.out.println("Checking <= and ==");
					mCode.addLine(allCmd.get("TAKE"), adrLhs);
					mCode.addLine(allCmd.get("SUB"), adrRhs);
					mCode.addLine(allCmd.get("TSTACC"), "0");
					// If not 0, then the next line is executed. This means that accumulator will be set 0 -> FALSE.
					missingJmp0.add( mCode.getProgCounter() );
					mCode.addLine(allCmd.get("JMP"), "9");
				}
				// rhs - lhs == 0 ?   (lhs >= rhs)?
				if(comparisonSignPlaces.get(">=") + comparisonSignPlaces.get("==") != -2 ){
					System.out.println("Checking >= and ==");
					mCode.addLine(allCmd.get("TAKE"), adrRhs);
					mCode.addLine(allCmd.get("SUB"), adrLhs);
					mCode.addLine(allCmd.get("TSTACC"), "0");
					// If not 0, then the next line is executed. This means that accumulator will be set 0 -> FALSE.
					missingJmp0.add( mCode.getProgCounter() );
					mCode.addLine(allCmd.get("JMP"), "9");
				}
				// If 0, then the the code jumps to the following line. This means that accumulator will be set 1 -> TRUE.
				missingJmp1.add( mCode.getProgCounter() );
				mCode.addLine(allCmd.get("JMP"), "9");
			} // End of handling in case of <= or == or >=
			
			// Handling in case of > or < or !=
			if(comparisonSignPlaces.get(">") + comparisonSignPlaces.get("<") + comparisonSignPlaces.get("!=") != -3 ) {
				// lhs - rhs > 0 ?   (lhs > rhs)?
				if(comparisonSignPlaces.get(">") + comparisonSignPlaces.get("!=") != -2 ){
					System.out.println("Checking > and !=");
					mCode.addLine(allCmd.get("TAKE"), adrLhs);
					mCode.addLine(allCmd.get("SUB"), adrRhs);
					mCode.addLine(allCmd.get("TSTACC"), "0");
					// If not 0, then the next line is executed. This means that accumulator will be set 1 -> TRUE.
					missingJmp1.add( mCode.getProgCounter() );
					mCode.addLine(allCmd.get("JMP"), "9");
				}
				// rhs - lhs > 0 ?   (lhs < rhs)?
				if(comparisonSignPlaces.get("<") + comparisonSignPlaces.get("!=") != -2 ){
					System.out.println("Checking < and !=");
					mCode.addLine(allCmd.get("TAKE"), adrRhs);
					mCode.addLine(allCmd.get("SUB"), adrLhs);
					mCode.addLine(allCmd.get("TSTACC"), "0");
					// If not 0, then the next line is executed. This means that accumulator will be set 1 -> TRUE.
					missingJmp1.add( mCode.getProgCounter() );
					mCode.addLine(allCmd.get("JMP"), "9");
				}
				// If 0, then the the code jumps to the following line. This means that accumulator will be set 0 -> FALSE.
				missingJmp0.add( mCode.getProgCounter() );
				mCode.addLine(allCmd.get("JMP"), "9");
			}

			// Finishing with setting boolean = 0 or = 1 only if a value or computation was evaluated, but not if a comparison was carried out.
			// With comparison, the jump points were given 'externally' and thus we can directly jump to those points in the program.
			if(!missingJmpExternallyGiven){
				// Here actual setting of acc=0 in case of false. Then jump to end.				
				lineJmp0 = mCode.getProgCounter();
				mCode.addLine(allCmd.get("RESACC"), "0");
				missingJmpEnd.add( mCode.getProgCounter() );
				mCode.addLine(allCmd.get("JMP"), "9");
				// Here actual setting of acc=1 in case of true. No need to jump to end, because already there afterwards.
				lineJmp1 = mCode.getProgCounter();
				mCode.addLine(allCmd.get("TAKE"), ram.getVariableAdressOrCreateNew("1"));
				
				// lineJmpEnd has to be set anyway because from acc=0 the jump must be available!
				lineJmpEnd = mCode.getProgCounter();
				
				// Now fill the missing jump points.
				setMissingJmps( lineJmp0, missingJmp0 );
				setMissingJmps( lineJmp1, missingJmp1 );
				setMissingJmps( lineJmpEnd, missingJmpEnd );
			}
			
			// Remove anonymous variable ram addresses. This affects only the ram handler. not directly the Johnny code.
			ram.removeAnonymousVariableAdress(adrLhs);
			ram.removeAnonymousVariableAdress(adrRhs);
				
		// Make + or - calculation.
		} else if(findOperatorAndReportException(s,"+",false,false)+findOperatorAndReportException(s,"-",false,false)!=-2){
			operator0 = findOperatorAndReportException(s,"+",false,false);
			operator1 = findOperatorAndReportException(s,"-",false,false);
			if(operator0 > operator1){
				lhs = getLHS(s,operator0); rhs = getRHS(s,operator0,1);
				adrRhs = calcAndSetTmpAdress(rhs);
				calcAndKeepInAccumulator(lhs);
				System.out.println("+   found. Calculation is: [" + lhs +"] + ["+ rhs + "]");
				mCode.addLine(allCmd.get("ADD"), adrRhs);
				ram.removeAnonymousVariableAdress(adrRhs);
			} else {
				lhs = getLHS(s,operator1); rhs = getRHS(s,operator1,1);
				adrRhs = calcAndSetTmpAdress(rhs);
				calcAndKeepInAccumulator(lhs);
				System.out.println("-   found. Calculation is: [" + lhs +"] - ["+ rhs + "]");
				mCode.addLine(allCmd.get("SUB"), adrRhs);
				ram.removeAnonymousVariableAdress(adrRhs);
			}
		// Get address of a variable.
		} else if(s.matches("[a-zA-z][a-zA-z0-9]*")) {
			mCode.addLine(allCmd.get("TAKE"), ram.getRamAdress(s));
		// Get addess of numeric pseudo variable. If not existing, create a new one.
		} else if(s.matches("[0-9]+")) {
			adrRhs = ram.getVariableAdressOrCreateNew(s);
			mCode.addLine(allCmd.get("TAKE"), adrRhs);
		// Analyse a function
		} else if (s.matches("[a-zA-z][a-zA-Z0-9]*( )*\\(.*")){ // s.substring(0,1).matches("[a-z]") && s.indexOf("(")!=-1
			s = s.trim();
			int bracketOpen = findOperatorAndReportException(s,"(",true,true);
			if(s.charAt(s.length()-1)!=')') {
				System.out.println("*** invalid function syntax. Stick to functionName(): " + s);
				System.exit(1);
			}
			int bracketClose = s.length()-1;
			String fun = s.substring(0,bracketOpen).trim();			
			String sIntoFun = s.substring(bracketOpen+1,bracketClose).trim();
			System.out.println("function found: \"" + fun + "\"");
			System.out.println("arguments are: (" + sIntoFun + ")");
			
			// Here follow the functions.
			if(fun.toLowerCase().equals("savevaluetoram")){ // First argument is value, second argument is address.
				String[] args = splitAndEvalElements(sIntoFun, 2);
				testForSingleVariableNameOrNumber(args[0]);
				testForSingleVariableNameOrNumber(args[1]);
				calcAndKeepInAccumulator(args[0]);
				
				if(ram.variableIsNumber(args[1])){
					if(ram.ramAdressIsAlreadySet(Integer.valueOf(args[1])) || ramAdditional.ramAdressIsAlreadySet(Integer.valueOf(args[1])) ){
						System.out.println("*** value cannot be stored directly into an adress that is already used for variable allocation.");
						System.exit(1);
					}
					mCode.addLine(allCmd.get("SAVE"), args[1]);
				} else  {
					mCode.addLine(allCmd.get("SVINDIR"), ram.getRamAdress(args[1]) );
				}
			
			} else if(fun.toLowerCase().equals("takevaluefromram")){ // Only one argument.
				String[] args = splitAndEvalElements(sIntoFun, 1);
				testForSingleVariableNameOrNumber(args[0]);
				if(ram.variableIsNumber(args[0])){ mCode.addLine(allCmd.get("TAKE"), args[0]); } else { mCode.addLine(allCmd.get("TKINDIR"), ram.getRamAdress(args[0])); }
				//testForSingleNumber(args[0]);
			} else if(fun.toLowerCase().equals("swapramplaces")){
				String[] args = splitAndEvalElements(sIntoFun, 2);
				testForSingleVariableNameOrNumber(args[0]);
				testForSingleVariableNameOrNumber(args[1]);
				boolean isNumber0 = ram.variableIsNumber(args[0]); //boolean isVar0 = ram.variableNameIsValid(args[0]);  
				boolean isNumber1 = ram.variableIsNumber(args[1]); //boolean isVar1 = ram.variableNameIsValid(args[1]);
	
				if(isNumber0){	mCode.addLine(allCmd.get("TAKE"), args[0]); } else { mCode.addLine(allCmd.get("TKINDIR"), ram.getRamAdress(args[0])); }
				String adr = ram.createNewAnonymVariableAdress();
				mCode.addLine(allCmd.get("SAVE"), adr);
				if(isNumber1){	mCode.addLine(allCmd.get("TAKE"), args[1]); } else { mCode.addLine(allCmd.get("TKINDIR"), ram.getRamAdress(args[1])); }
				if(isNumber0){	mCode.addLine(allCmd.get("SAVE"), args[0]); } else { mCode.addLine(allCmd.get("SVINDIR"), ram.getRamAdress(args[0])); }
				mCode.addLine(allCmd.get("TKINDIR"), ram.getRamAdress(adr));
				if(isNumber1){	mCode.addLine(allCmd.get("SAVE"), args[1]); } else { mCode.addLine(allCmd.get("SVINDIR"), ram.getRamAdress(args[1])); }
				ram.removeAnonymousVariableAdress(adr);
				
			} else {
				System.out.println("*** unknown function!");
				System.exit(1);
			}
			
		} else if(!s.equals("")){
			System.out.println("*** invalid syntax: " + s);
			System.exit(1);
		}
		
		return -1;
	}
	
	// Method to split "," separated String to Array and evaluate each Array entry.
	private String[] splitAndEvalElements(String s, int numberOfArguments){
		java.util.ArrayList<String> arrList = new java.util.ArrayList<String>();
		int lastComma = 0;
		for(int i=0; i<s.length(); i++){
			if(s.charAt(i)==',') {
				arrList.add(s.substring(lastComma, i).trim());
				lastComma = i+1;
			}
		}
		if(lastComma==s.length()) {
			System.out.println("*** Last input into function must not be a \",\"");
			System.exit(1);
		}
		arrList.add(s.substring(lastComma, s.length()).trim());
		if(arrList.size()>numberOfArguments){
			System.out.println("*** maximally " + numberOfArguments + " arguments allowed but " + arrList.size() + " given.");
			System.exit(1);
		}
		String[] sArr = new String[arrList.size()];
		sArr = arrList.toArray(sArr);
		return sArr;
	}
	// Method to set all missing jumps that have been created when evaluating conditions in while/if/else
	private void setMissingJmps(int lineJmp, ArrayList<Integer> missingJmp){
		for(Integer mJ : missingJmp){
			System.out.println("Line to jump to: " + lineJmp + " ... is written into the missing jump line: " + mJ);
			mCode.writeSpecificLine(allCmd.get("JMP"), lineJmp+"", mJ);
		}
		lineJmp = -1;
		missingJmp.clear();
	}
	// Method to find places of all operators.
	private HashMap<String, Integer> findAllOperators(String s, String[] operators){
		HashMap<String, Integer> places = new HashMap<>();
		for(int i=0; i<operators.length; i++){
			places.put(operators[i], findOperatorAndReportException(s, operators[i], false, false));
		}
		return places;
	}
	// Method to get index of first number not -1 in an array
	private int getIndexOfFirstNumberGreaterThanThreshold(Integer[] numbers, int threshold){
		for(int i=0; i<numbers.length; i++){
			if(numbers[i] > threshold) return i;
		}
		System.out.println("*** Internal error in code. Value not found.");
		System.exit(1);
		return -1;
	}
	private int getIndexOfFirstNumberGreaterThanThreshold(Collection<Integer> numbers, int threshold){
		return getIndexOfFirstNumberGreaterThanThreshold( numbers.toArray(new Integer[numbers.size()]), threshold );
	}
	
	
	public int compile(String progIn) {
		HashMap<String, ArrayList<Integer>> breakJmpContainer = new HashMap<>();
		return compile(progIn, false, breakJmpContainer);
	}
	private int compile(String progIn, HashMap<String, ArrayList<Integer>> breakJmpContainer) {
		return compile(progIn, false, breakJmpContainer);
	}
	private int compile(String progIn, boolean doNotExit, HashMap<String, ArrayList<Integer>> breakJmpContainer){
		String str, progIn0, progIn1;
		int placeOfOp1 = -1;
		int placeOfOp2 = -1;

		// Preparing missing lines for while and if/else
		int lineJmpTrue, lineJmpFalse, lineJmpEnd, lineJmpCondition;
		lineJmpTrue = -1; lineJmpFalse = -1; lineJmpEnd = -1; lineJmpCondition = -1;
		
		ArrayList<Integer> missingJmpTrue, missingJmpFalse, missingJmpEnd;
		missingJmpTrue = new ArrayList<Integer>(); missingJmpFalse = new ArrayList<Integer>(); missingJmpEnd = new ArrayList<Integer>(); 
		HashMap<String, ArrayList<Integer>> newBreakJmpContainer;
				
		progIn = progIn.trim();
		// Check for unbalanced brackets.
		if(progIn.replaceAll("\\(", "").length()!=progIn.replaceAll("\\)", "").length() ||
				progIn.replaceAll("\\{", "").length()!=progIn.replaceAll("\\}", "").length() ||
				progIn.replaceAll("\\[", "").length()!=progIn.replaceAll("\\]", "").length() ) {
			System.out.println("*** Unbalanced brackets!!! (, [ or {");
			System.exit(1);
		}

		// Look for ; or \n. Take the left part (e.g. the fist line) and calculate it further.
		System.out.println("-- First compilation step.");
		placeOfOp1 = findOperatorAndReportException(progIn, new String[]{";", "\n"}, false, true);
		// If no separator left, this might be the last line.
		if(placeOfOp1 == -1){
			progIn0 = progIn;
			progIn1 = "";
		} else {
			progIn0 = progIn.substring(0, placeOfOp1).trim();
			progIn1 = progIn.substring(placeOfOp1+1, progIn.length()).trim();
		}
		// If line 0 is empty or uncommented, then compile line 1.
		if(progIn0.equals("") || progIn0.startsWith("#") || progIn0.startsWith("//")) {
			System.out.println("This line will be skipped: " + progIn0);
			if(progIn1.equals("")){
				finishAndSave(doNotExit);
			}
			compile(progIn1, breakJmpContainer);
		}

		System.out.println(progIn0);
		// Report syntax failures -> Only "a = 1" is allowed. Not "a=1" 
		if(progIn0.matches("[a-zA-Z0-9]=[^= ]")) { // ".*=[a-zA-Z0-9].*|.*[a-zA-Z0-9]=.*"
			System.out.println("*** invalid syntax. Always use spaces for left hand assignments. Like \"a = b;\" NOT \"a=b;\" ");
			System.exit(1);
		}
		
		// Trim String
		str = progIn0.trim();
		
		// Prepare container that holds the missingJmpEnd
		// In case there is a break within the *WHILE* action, then use (the new) missingJmpFalse from this evaluation level. 
		if(str.startsWith("while")) {
			newBreakJmpContainer = new HashMap<>();
			newBreakJmpContainer.put("missingJmpFalse", missingJmpFalse);
		// Else, forward the existing breakJmpContainer from the upper level.
		} else {
			newBreakJmpContainer = breakJmpContainer;
		}

		// Find break or while/if condition.
		if(str.equals("break")) {
			if(breakJmpContainer.containsKey("missingJmpFalse")){
				System.out.println("break found. Setting jump point to end of while statement.");
				breakJmpContainer.get("missingJmpFalse").add(mCode.getProgCounter());
				mCode.addLine(allCmd.get("JMP"), "9");
			} else {
				System.out.println("*** break is only allowed within while(){} statements.");
				System.exit(1);
			}
		} else if( str.startsWith("while") || str.startsWith("if") ){
			boolean whileCond = str.startsWith("while");
			if(whileCond){
				System.out.println("while satemet found.");
				str = str.substring(("while").length(), str.length()).trim();
			} else {
				System.out.println("if statemet found.");
				str = str.substring(("if").length(), str.length()).trim();
			}

			// Extract condition out of the brackets ()			
			placeOfOp1 = findOperatorAndReportException(str, "(", true, true);
			placeOfOp2 = findOperatorAndReportException(str, ")", true, true);
			// System.out.println(str); System.out.println(placeOfOp1); System.out.println(placeOfOp2);
			if(placeOfOp1==-1 || placeOfOp2==-1){
				System.out.println("*** invalid syntax. Please stick to while/if (...) {...}. Note that { has to start in same line as while.");
				System.exit(1);
			}
			String condition = str.substring(placeOfOp1+1, placeOfOp2);
			System.out.println("   condition is: " + condition);
			lineJmpCondition = mCode.getProgCounter();
			
			// If condition is a comparison then handle specially for faster performance.
			if(condition.matches(".*[<=>!].*")) {
				HashMap<String,ArrayList<Integer>> missingJmpContainer = new HashMap<>();
				missingJmpContainer.put("missingJmpTrue", missingJmpTrue);
				missingJmpContainer.put("missingJmpFalse", missingJmpFalse);
				missingJmpContainer.put("missingJmpEnd", missingJmpEnd);
				calcAndKeepInAccumulator(condition, missingJmpContainer);
			// If condition is a calculation, or a value like variable, 0, 1, then test for true/false
			} else {
				calcAndKeepInAccumulator(condition);
				// Check if result of condition evaluation is 0 or 1. 1 means true. In this case TSTACC will skip one line. Then jump to according blocks.
				mCode.addLine(allCmd.get("TSTACC"), "0");
				missingJmpTrue.add(mCode.getProgCounter());
				mCode.addLine(allCmd.get("JMP"), "9");
				missingJmpFalse.add(mCode.getProgCounter());
				mCode.addLine(allCmd.get("JMP"), "9");
			}
			

			// Extraction action out of {}
			if(str.length() == placeOfOp2+1){
				System.out.println("*** invalid syntax. Please stick to while/if (...) {...}. Note that { has to start in same line as while.");
				System.exit(1);
			}
			placeOfOp1 = findOperatorAndReportException(str, new String[]{"{"}, true, true);
			placeOfOp2 = findOperatorAndReportException(str, new String[]{"}"}, true, true);
			// System.out.println(str); System.out.println(placeOfOp1); System.out.println(placeOfOp2);
			if(placeOfOp1==-1 || placeOfOp2==-1){
				System.out.println("*** invalid syntax. Please stick to while/if (...) {...}");
				System.exit(1);
			}
			String action = str.substring(placeOfOp1+1, placeOfOp2);
			str = str.substring(placeOfOp2+1, str.length()).trim();
			//String action = clearBrackets(str); // Hier Baustelle 17-03-14
			
			System.out.println("   action is: " + action);
			// Set true-jump-point and compile action
			lineJmpTrue = mCode.getProgCounter();
			 // If there was a "break" in the evaluated expression, then there is JMP point that has not yet been filled with the right value.
			int breakPoint = compile(action, true, newBreakJmpContainer);
			if(breakPoint != -1) missingJmpFalse.add( breakPoint );
			
			System.out.println("--- AFTER ACTION ---");
			// After action, in case of while condition, jump to condition again.
			if(whileCond){
				mCode.addLine(allCmd.get("JMP"), lineJmpCondition);
			// In case of if-else, set the end-jump-point after the true block
			} else if(str.startsWith("else")) {
				missingJmpEnd.add( mCode.getProgCounter() );
				mCode.addLine(allCmd.get("JMP"), "9");
			}
			// Set false-jump-point
			lineJmpFalse = mCode.getProgCounter();
			// If there is a rest with else, then extract it.
			if(str.startsWith("else")) {					
				str = str.substring(4,str.length());
				placeOfOp1 = findOperatorAndReportException(str, "{", true, true);
				placeOfOp2 = findOperatorAndReportException(str, "}", true, true);
				//					System.out.println(str); System.out.println(placeOfOp1); System.out.println(placeOfOp2);
				if(placeOfOp1==-1 || placeOfOp2==-1){
					System.out.println("*** invalid syntax. Please stick to if (...) {...} else {...}");
				}
				action = str.substring(placeOfOp1+1, placeOfOp2);
				System.out.println("   else action is: " + action);
				compile(action, true, breakJmpContainer);
				lineJmpEnd = mCode.getProgCounter();
			}

			System.out.println("Adding missing true jumps");
			setMissingJmps(lineJmpTrue, missingJmpTrue);
			System.out.println("Adding missing false jumps");
			setMissingJmps(lineJmpFalse, missingJmpFalse);
			System.out.println("Adding missing end jumps");
			setMissingJmps(lineJmpEnd, missingJmpEnd);
			// Look for a++ or a--
		} else if(str.matches("[a-zA-Z][a-zA-z0-9]*\\+\\+")){
			System.out.println("++ found. Incrementing variable. " + progIn0);
			mCode.addLine(allCmd.get("INC"), ram.getRamAdress(progIn0.replaceAll("\\+", "")));
		} else if(str.matches("[a-zA-Z][a-zA-z0-9]*\\-\\-")){
			System.out.println("-- found. Incrementing variable. " + progIn0);
			mCode.addLine(allCmd.get("DEC"), ram.getRamAdress(progIn0.replaceAll("\\-", "")));
		} else {
			calcAndKeepInAccumulator(str);
		}

		if(!progIn1.equals("")) {
			compile(progIn1, doNotExit, breakJmpContainer);
		} else {
			finishAndSave(doNotExit);
		}
		
		return -1;
	}

	private void testForSingleVariableNameOrNumber(String str){
		if(!str.matches("[a-zA-z0-9]+")){
			System.out.println("*** number or variable expected!\n" + str);
			System.exit(1);
		}
	}
	private void testForSingleVariableName(String str){
		if(!str.matches("[a-zA-z][a-zA-z0-9]*")){
			System.out.println("*** invalid variable name. A variable has to start win a character and only containt character or numbers:\"" + str + "\"");
			System.exit(1);
		}
	}
//	private void testForSingleNumber(String str){
//		if(!str.matches("[0-9]+")){
//			System.out.println("*** invalid number. Only digits expected:\"" + str + "\"");
//			System.exit(1);
//		}
//	}
	private String getLHS(String str, int placeOfOp){
		return str.substring(0, placeOfOp).trim();
	}
	private String getRHS(String str, int placeOfOp, int lengthOfSign){
		return str.substring(placeOfOp+lengthOfSign, str.length()).trim();
	}
	public String getProgString(){
		return this.prog;
	}
	private void finishAndSave(boolean doNotExit){
		if(!doNotExit){
			mCode.addLine(allCmd.get("HLT"), "0");
			// String[] str = new String[MAX_RAM_ADRESSES_JOHNNY-maxRamVariableAdress-1];
			String[] str = new String[MAX_RAM_ADRESSES_JOHNNY-maxRamAdditionalAdress-1];
			for(int i=0; i<str.length; i++) str[i] = "00000";
			(new FileReadWriteUtils(machineCodeFile)).writeArrayToFile(concatenateArrays(concatenateArrays(concatenateArrays(
					mCode.getFullCode(), ram.convertRamToArray()), ramAdditional.convertRamToArray()), str));
			System.out.println("*** Success! Compilation complete! ***");
			System.exit(0);
		}
	}
	private <T> T[] concatenateArrays (T[] a, T[] b) {
		int aLen = a.length;
		int bLen = b.length;

		@SuppressWarnings("unchecked")
		T[] c = (T[]) Array.newInstance(a.getClass().getComponentType(), aLen+bLen);
		System.arraycopy(a, 0, c, 0, aLen);
		System.arraycopy(b, 0, c, aLen, bLen);

		return c;
	}
	// Method to write values into RAM.
	public void writeInitialValuesIntoRamAdresses(Integer[] values, int ramStartAdress){
		for(int i=0; i<values.length; i++){
			ramAdditional.storeValueIntoExactRamAdress(values[i], ramStartAdress+i);
		}
	}

	// Method to find sign outside bracket
	private int findOperatorAndReportException(String s, String searchString, boolean ignoreBrakets, boolean beginAtStart){
		return findOperatorAndReportException(s, new String[]{searchString}, ignoreBrakets, beginAtStart);
	}
	private int findOperatorAndReportException(String s, String[] searchString, boolean ignoreBrakets, boolean beginAtStart){
		int strL = searchString[0].length();
		if(searchString.length>0) for(int i=0; i<searchString.length; i++) if(strL != searchString[i].length()) {
			System.out.println("*** All strings in searchString must have equal length!");
			System.exit(1);
		}
		if(s.length()<searchString[0].length()) return -1;
		int bracketCounter0 = 0;
		int bracketCounter1 = 0;
		int bracketCounter2 = 0;
		int addToI;

		int iStop, i;
		if(beginAtStart){
			i = 0;
			iStop = s.length()-strL+1;
			addToI = 0;
		} else {
			i = s.length()-strL;
			iStop = -1;
			addToI = searchString[0].length()-1;
		}
		while(true){
			if(i==iStop) break;
			
			if(s.charAt(i+addToI)==')') bracketCounter0--; else if(s.charAt(i+addToI)=='(') bracketCounter0++;
			if(s.charAt(i+addToI)==']') bracketCounter1--; else if(s.charAt(i+addToI)=='[') bracketCounter1++;
			if(s.charAt(i+addToI)=='}') bracketCounter2--; else if(s.charAt(i+addToI)=='{') bracketCounter2++;

			for(int i2=0; i2 < searchString.length; i2++) {
//				System.out.println("string=" + s.substring(i,i+searchString[i2].length()) + " searchString[i2]=" + searchString[i2] +
//						" bracketCounter0=" + bracketCounter0 + " bracketCounter1=" + bracketCounter1 + " bracketCounter2=" + bracketCounter2);
				if( s.substring(i,i+searchString[i2].length()).equals(searchString[i2]) ) {
					if( bracketCounter0==0 && bracketCounter1==0 && bracketCounter2==0 ) return i;
					if( beginAtStart && searchString[i2].equals("(") && bracketCounter0== 1 && bracketCounter1== 0 && bracketCounter2== 0 ) return i;
					if(!beginAtStart && searchString[i2].equals(")") && bracketCounter0==-1 && bracketCounter1== 0 && bracketCounter2== 0 ) return i;
					if( beginAtStart && searchString[i2].equals("[") && bracketCounter0== 0 && bracketCounter1== 1 && bracketCounter2== 0 ) return i;
					if(!beginAtStart && searchString[i2].equals("]") && bracketCounter0== 0 && bracketCounter1==-1 && bracketCounter2== 0 ) return i;
					if( beginAtStart && searchString[i2].equals("{") && bracketCounter0== 0 && bracketCounter1== 0 && bracketCounter2== 1 ) return i;
					if(!beginAtStart && searchString[i2].equals("}") && bracketCounter0== 0 && bracketCounter1== 0 && bracketCounter2==-1 ) return i;
				}
			}
//			System.out.println(bracketCounter0 +"   "+ s.charAt(i)); System.out.println("\""+s.substring(i,i+searchString[0].length())+"\"");
			if(beginAtStart) i++; else i--;
		}
		return -1;
	}

//	// Method to remove brackets from outside of String.
//	private String clearBrackets(String str){
//		str = str.trim();
//		if(str.charAt(0)=='(' && str.charAt(str.length()-1)==')') return str.substring(1, str.length()-1).trim();
//		if(str.charAt(0)=='[' && str.charAt(str.length()-1)==']') return str.substring(1, str.length()-1).trim();
//		if(str.charAt(0)=='{' && str.charAt(str.length()-1)=='}') return str.substring(1, str.length()-1).trim();
//		System.out.println("Either no opening or no closing brackets!\n" + str);
//		
//		System.exit(1);
//		return str;
//	}

}
