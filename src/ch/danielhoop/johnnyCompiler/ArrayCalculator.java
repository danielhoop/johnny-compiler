package ch.danielhoop.johnnyCompiler;

import java.util.Collection;

class ArrayCalculator {
	
	public ArrayCalculator(){}

	// Method to calculate sum of array
	public static int sum(int[] arr){
		int sum = 0;
		for(int i=0; i<arr.length; i++) sum += arr[i];
		return sum;
	}
	public static int sum(Integer[] arr){
		int sum = 0;
		for(int i=0; i<arr.length; i++) sum += arr[i];
		return sum;
	}
	public static int sum(Collection<Integer> arr){
		return sum( arr.toArray(new Integer[arr.size()]) );
	}
//	// Method to calculate sum of array
//	public double sum(Double[] arr){
//		double sum = 0;
//		for(int i=0; i<arr.length; i++) sum += arr[i];
//		return sum;
//	}
//	public double sum(Collection<Double> arr){
//		return sum( arr.toArray(new Double[arr.size()]) );
//	}
//	
//	// Method to calculate mean
//	private double mean(double[] arr){
//		return sum(arr)/arr.length;
//	}
//	
//	// Method to calculate variance
//	private double var(double[] arr){
//		double[] diffPow2 = new double[arr.length];
//		double m = mean(arr);
//		for(int i=0; i<arr.length; i++) diffPow2[i] = Math.pow(arr[i]-m, 2);
//		//if(debug) standardOut.println("mean:"+m+" sumDiffs:"+sum(diffPow2)+" length-1:"+(arr.length-1));
//		return sum(diffPow2)/(arr.length-1); // This is var for a sample. For a population it would be: mean(diffPow2);
//	}
//	// Method to calculate standard deviation
//	private double sd(double[] arr){
//		return Math.sqrt(var(arr));
//	}
//
//	// Method to calculate max
//	private double max(double[] arr){
//		double maxOfArr = arr[0];
//		for(int i=0; i<arr.length; i++) if(arr[i]>maxOfArr) maxOfArr = arr[i];
//		return maxOfArr;
//	}
//	// Method to calculate min
//	private double min(double[] arr){
//		double minOfArr = arr[0];
//		for(int i=0; i<arr.length; i++) if(arr[i]<minOfArr) minOfArr = arr[i];
//		return minOfArr;
//	}
	
}
