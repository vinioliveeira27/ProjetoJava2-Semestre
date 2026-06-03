package util;

public class Cores {

    
    
    
    
    
    public static final String RESET    = "\u001B[0m";
    public static final String BOLD     = "\u001B[1m";
    public static final String VERDE    = "\u001B[32m";   
    public static final String AMARELO  = "\u001B[33m";   
    public static final String AZUL     = "\u001B[34m";   
    public static final String CIANO    = "\u001B[36m";   
    public static final String VERMELHO = "\u001B[31m";   
    public static final String BRANCO   = "\u001B[37m";   
    public static final String LARANJA  = "\u001B[38;5;208m"; 

    
    
    
    
    
    public static String verde(String s)    { return VERDE    + s + RESET; }
    public static String amarelo(String s)  { return AMARELO  + s + RESET; }
    public static String azul(String s)     { return AZUL     + s + RESET; }
    public static String ciano(String s)    { return CIANO    + s + RESET; }
    public static String vermelho(String s) { return VERMELHO + s + RESET; }
    public static String laranja(String s)  { return LARANJA  + s + RESET; }
    public static String negrito(String s)  { return BOLD     + s + RESET; }
}
