package ch.danielhoop.utils;

/**
 * Class to find operators in strings, but only outside brackets. E.g. look for a "+" sign: (1+1)+(1+1). -> Result will be 5.
 * If no occurence is found, -1 is returned. 
 * @author Daniel Hoop
 * @version 2018.02.24
 */
public class OperatorFinderForStrings {
	
	/**
	 * Method to find an operator in a string, but not if it's inside brackets. All bracket types ()[]{} are supported.
	 * E.g. look for a "+" sign: (1+1)+(1+1). -> Result will be 5.
	 * @param s The string in which to search.
	 * @param searchString The string (operator) to search for.
	 * @param ignoreBrakets Should brackets be ignored and simply the first occurrence be found?
	 * @param beginAtStart Default is to begin the search at the end of the string. Set true in order to begin at the beginning of the string.
	 * @return
	 * @throws IllegalArgumentException
	 */
	public static int find(String s, String searchString, boolean ignoreBrakets, boolean beginAtStart) {
		// The Exception cannot occur in this case!
		try{ return find(s, new String[]{searchString}, ignoreBrakets, beginAtStart);
		} catch (Exception e) { e.printStackTrace(); }
		return -1;
	}
	/**
	 * 
	 * @param s
	 * @param searchString
	 * @param ignoreBrakets
	 * @param beginAtStart
	 * @return
	 * @throws IllegalArgumentException
	 */
	
	public static int find(String s, String[] searchString, boolean ignoreBrakets, boolean beginAtStart) throws IllegalArgumentException {
		int strL = searchString[0].length();
		if(searchString.length>0) for(int i=0; i<searchString.length; i++) if(strL != searchString[i].length()) {
			throw new IllegalArgumentException("All strings in searchString must have equal number of characters.");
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
//					System.out.println("string=" + s.substring(i,i+searchString[i2].length()) + " searchString[i2]=" + searchString[i2] +
//							" bracketCounter0=" + bracketCounter0 + " bracketCounter1=" + bracketCounter1 + " bracketCounter2=" + bracketCounter2);
				if( s.substring(i,i+searchString[i2].length()).equals(searchString[i2]) ) {
					if( ignoreBrakets || (bracketCounter0==0 && bracketCounter1==0 && bracketCounter2==0) ) return i;
					if( beginAtStart && searchString[i2].equals("(") && bracketCounter0== 1 && bracketCounter1== 0 && bracketCounter2== 0 ) return i;
					if(!beginAtStart && searchString[i2].equals(")") && bracketCounter0==-1 && bracketCounter1== 0 && bracketCounter2== 0 ) return i;
					if( beginAtStart && searchString[i2].equals("[") && bracketCounter0== 0 && bracketCounter1== 1 && bracketCounter2== 0 ) return i;
					if(!beginAtStart && searchString[i2].equals("]") && bracketCounter0== 0 && bracketCounter1==-1 && bracketCounter2== 0 ) return i;
					if( beginAtStart && searchString[i2].equals("{") && bracketCounter0== 0 && bracketCounter1== 0 && bracketCounter2== 1 ) return i;
					if(!beginAtStart && searchString[i2].equals("}") && bracketCounter0== 0 && bracketCounter1== 0 && bracketCounter2==-1 ) return i;
				}
			}
//				System.out.println(bracketCounter0 +"   "+ s.charAt(i)); System.out.println("\""+s.substring(i,i+searchString[0].length())+"\"");
				if(beginAtStart) i++; else i--;
			}
			return -1;
		}
}
