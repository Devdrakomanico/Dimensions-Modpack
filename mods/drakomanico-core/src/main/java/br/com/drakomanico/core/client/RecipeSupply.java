package br.com.drakomanico.core.client;

import java.util.Arrays;

/** Client preview only: maximum allocation of stock units to ingredient alternatives. */
public final class RecipeSupply {
    private RecipeSupply(){}
    public static int[] assign(int[] stock,boolean[][] accepts){
        int[] allocation=new int[accepts.length],used=new int[stock.length];Arrays.fill(allocation,-1);
        for(int i=0;i<accepts.length;i++){
            if(accepts[i].length!=stock.length)throw new IllegalArgumentException("Stock dimensions differ");
        }
        for(int i=0;i<accepts.length;i++)place(i,stock,accepts,allocation,used,new boolean[stock.length]);
        return allocation;
    }
    private static boolean place(int ingredient,int[] stock,boolean[][] accepts,int[] allocation,int[] used,boolean[] seen){
        for(int item=0;item<stock.length;item++)if(accepts[ingredient][item]&&!seen[item]&&stock[item]>0){
            seen[item]=true;
            if(used[item]<stock[item]){move(ingredient,item,allocation,used);return true;}
            for(int other=0;other<allocation.length;other++)if(allocation[other]==item&&place(other,stock,accepts,allocation,used,seen)){
                move(ingredient,item,allocation,used);return true;
            }
        }
        return false;
    }
    private static void move(int ingredient,int item,int[] allocation,int[] used){if(allocation[ingredient]>=0)used[allocation[ingredient]]--;allocation[ingredient]=item;used[item]++;}
}
