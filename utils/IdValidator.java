package utils;

public class IdValidator{

    // Parses IDs such as V1, v1 or a bare 1 when V is expected.
    public static int parse(String token, char expectedPrefix){
        return parseWithPrefixes(token, String.valueOf(Character.toUpperCase(expectedPrefix)));
    }

    // Request IDs may be written as R1 or E1 (or a bare 1).
    // The caller checks whether the prefix matches the request's real type.
    public static int parseRequest(String token){
        return parseWithPrefixes(token, "RE");
    }

    private static int parseWithPrefixes(String token, String allowedPrefixes){
        if(token==null || token.isBlank()){
            throw new IllegalArgumentException("ID cannot be empty.");
        }
        String id=token.trim();
        String example=allowedPrefixes.length()==1 ? allowedPrefixes+"1" : "R1 or E1";

        String digits=id;
        char first=Character.toUpperCase(id.charAt(0));
        if(Character.isLetter(first)){
            if(allowedPrefixes.indexOf(first)==-1){
                throw new IllegalArgumentException("Invalid ID "+id+": expected an ID like "+example+".");
            }
            digits=id.substring(1);
        }

        if(digits.isEmpty()){
            throw new IllegalArgumentException("Invalid ID "+id+": the number is missing.");
        }
        if(digits.charAt(0)=='-'){
            throw new IllegalArgumentException("Invalid ID "+id+": the number must be positive.");
        }
        for(int i=0;i<digits.length();++i){
            char c=digits.charAt(i);
            if(c<'0' || c>'9'){
                throw new IllegalArgumentException("Invalid ID "+id+": expected an ID like "+example+".");
            }
        }

        int number;
        try{
            number=Integer.parseInt(digits);
        } catch(NumberFormatException e){
            throw new IllegalArgumentException("Invalid ID "+id+": the number is too large.");
        }
        if(number==0){
            throw new IllegalArgumentException("Invalid ID "+id+": the number must be positive.");
        }
        return number;
    }
}