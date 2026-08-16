package ch.danielhoop.utils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Class to interpret command line arguments and convert them into a Java Object
 * @author Daniel Hoop
 * @version 2018.02.06
 */
public class ArgumentInterpreter {

	public String argStringRegex = "(\\-){1,2}.+"; 
	private HashMap<String, String> map;
	private String[] minimumArgs, missingArgs;

	/**
	 * Method to interpret command line arguments and convert them into a Map.
	 * @param args Array of arguments as given by the command line. Arguments can look like -asdf OR --asdf
	 * @param minimumArgs The minimum required arguments that must be given.
	 * @return A map that contains the name of each given argument (key) with corresponding value. Note that - and -- will not be contained in the keys.
	 */
	public Map<String, String> argsToMap(String[] args, String[] minimumArgs){
		this.map = new HashMap<>();
		this.minimumArgs = minimumArgs;
		this.missingArgs = new String[0];

		if(args.length == 0) {
			if(minimumArgs.length>0){
				throw new IllegalArgumentException("Please provide at least the following arguments: " + arrayToString(minimumArgs));				
			}
			return map;
		} else if (args.length>1 && !args[0].matches(argStringRegex)){
			throw new IllegalArgumentException("If more than 1 word is given as argument, the first must look like -i or --input");
		} else {
			boolean addKey = false;
			String lastKey = "";
			for(int i=0; i<args.length; i++){
				addKey = args[i].matches(argStringRegex);
				if(addKey){
					lastKey = args[i].substring( args[i].charAt(1)=='-' ? 2 : 1 );
					map.put(lastKey, ""); // In case no argument will be given later. 
				} else {
					map.put(lastKey, args[i]);
				}

			}
		}
		if( !areMiminumArgumentsProvided() ){
			throw new IllegalArgumentException("Please provide at least the following arguments: " + arrayToString(minimumArgs)
			+ "\nThese arguments are missing: " + arrayToString(missingArgs));
		}
		return map;
	}

	public Map<String, String> argsToMap(String[] args) {
		return argsToMap(args, new String[0]);
	}
	
	public static boolean argIsSetEmptyOrTrue(String argName, Map<String, String> args){
		return args.containsKey(argName) && (args.get(argName).equals("") || args.get(argName).toLowerCase().equals("true"));
	}
	public static boolean argIsSetFalse(String argName, Map<String, String> args){
		return args.containsKey(argName) && args.get(argName).toLowerCase().equals("false");
	}
	
	private String arrayToString(String[] array){
		if(array.length == 0) return "";
		
		StringBuilder b = new StringBuilder();
		for(int i=0; i<array.length; i++){
			b.append("-" + array[i]);
			if(i < array.length-1 ) b.append(" ");				
		}
		return b.toString();
	}

	private boolean areMiminumArgumentsProvided(){
		if(minimumArgs.length==0) return true;
		boolean allProvided = true;

		List<String> m = new ArrayList<String>();
		List<String> k = new ArrayList<String>(map.keySet());
		for(int i=0; i<minimumArgs.length; i++){
			if( !k.contains(minimumArgs[i]) ) {
				m.add( minimumArgs[i] );
				allProvided = false;
			}
		}
		missingArgs = m.toArray(new String[]{});
		return allProvided;
	}
}
