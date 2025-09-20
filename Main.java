import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.math.BigInteger;
import java.util.*;
import org.json.*;

public class Main {

    static class Root {
        int x;
        int base;
        String val;
        Root(int x,int base,String val){this.x=x;this.base=base;this.val=val;}
    }

    public static void main(String[] args) throws Exception {
        String[] files = {"testcase1.json", "testcase2.json"};

        for (String f : files) {
            BigInteger secret = computeSecretFromFile(f);
            System.out.println(secret);  // only print c
        }
    }

    private static BigInteger computeSecretFromFile(String filename) throws Exception {
        String s = new String(Files.readAllBytes(Paths.get(filename)), StandardCharsets.UTF_8);
        JSONObject obj = new JSONObject(s);

        JSONObject keys = obj.getJSONObject("keys");
        int k = keys.getInt("k");

        List<Root> roots = new ArrayList<>();
        for(String key : obj.keySet()) {
            if(key.equals("keys")) continue;
            JSONObject r = obj.getJSONObject(key);
            roots.add(new Root(Integer.parseInt(key),
                               Integer.parseInt(r.getString("base")),
                               r.getString("value")));
        }

        // sort and take first k
        roots.sort(Comparator.comparingInt(r -> r.x));
        List<BigInteger> xs = new ArrayList<>();
        List<BigInteger> ys = new ArrayList<>();
        for(int i=0;i<k;i++){
            Root r = roots.get(i);
            xs.add(BigInteger.valueOf(r.x));
            ys.add(new BigInteger(r.val, r.base));
        }

        return lagrangeF0(xs, ys);
    }

    private static BigInteger lagrangeF0(List<BigInteger> xs, List<BigInteger> ys){
        int k = xs.size();
        BigInteger[] numer = new BigInteger[k];
        BigInteger[] denom = new BigInteger[k];

        for(int i=0;i<k;i++){
            BigInteger n = BigInteger.ONE;
            BigInteger d = BigInteger.ONE;
            for(int j=0;j<k;j++){
                if(i==j) continue;
                n = n.multiply(xs.get(j).negate());
                d = d.multiply(xs.get(i).subtract(xs.get(j)));
            }
            numer[i]=n;
            denom[i]=d;
        }

        BigInteger commonDen = BigInteger.ONE;
        for(BigInteger d : denom){
            BigInteger dAbs = d.abs();
            BigInteger gcd = commonDen.gcd(dAbs);
            commonDen = commonDen.divide(gcd).multiply(dAbs);
        }

        BigInteger totalNum = BigInteger.ZERO;
        for(int i=0;i<k;i++){
            BigInteger multiplier = commonDen.divide(denom[i].abs());
            if(denom[i].signum()<0) multiplier = multiplier.negate();
            BigInteger term = ys.get(i).multiply(numer[i]).multiply(multiplier);
            totalNum = totalNum.add(term);
        }

        BigInteger[] res = totalNum.divideAndRemainder(commonDen);
        if(!res[1].equals(BigInteger.ZERO)) throw new RuntimeException("Result not integer");
        return res[0];
    }
}