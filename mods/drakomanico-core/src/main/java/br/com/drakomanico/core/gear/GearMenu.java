package br.com.drakomanico.core.gear;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
public final class GearMenu extends AbstractContainerMenu {
    public final SimpleContainer input=new SimpleContainer(2);private final Player owner;private final ContainerData data=new SimpleContainerData(1);private long lastAction=Long.MIN_VALUE;
    public GearMenu(int id,Inventory inventory){super(GearRegistration.MENU.get(),id);owner=inventory.player;
        addSlot(new Slot(input,0,239,128){@Override public boolean mayPlace(ItemStack s){return GearRules.eligible(s);}@Override public int getMaxStackSize(){return 1;}});
        addSlot(new Slot(input,1,343,128){@Override public boolean mayPlace(ItemStack s){return GearRegistration.material(s);}});
        for(int row=0;row<3;row++)for(int col=0;col<9;col++)addSlot(new Slot(inventory,col+row*9+9,219+col*18,250+row*18));
        for(int col=0;col<9;col++)addSlot(new Slot(inventory,col,219+col*18,311));addDataSlots(data);
    }
    public int result(){return data.get(0);}
    private boolean result(int code){data.set(0,code);broadcastChanges();return code==1||code==2;}
    @Override public boolean clickMenuButton(Player player,int action){
        if(!(player instanceof ServerPlayer p)||p!=owner||p.containerMenu!=this||!stillValid(p)||!p.server.isSameThread())return false;
        if(action!=0&&action!=1)return false;
        long now=p.serverLevel().getGameTime();if(lastAction!=Long.MIN_VALUE&&now-lastAction<5)return false;lastAction=now;
        var gear=input.getItem(0);var material=input.getItem(1);if(!GearRules.eligible(gear))return result(3);
        try{
            // Rejected actions must leave the actual stack byte-for-byte unchanged.
            var changed=gear.copy();GearSystem.initialize(changed,0,p.getRandom().nextInt(4));var before=GearData.read(changed).orElseThrow();GearData next;int count,cost;
            if(action==0){String rune=GearRegistration.rune(material);if(rune.equals("none")||!GearRules.accepts(gear,rune))return result(4);next=before.imbue(rune);count=1;cost=2;}
            else if(action==1){if(before.tier()==6)return result(7);if(before.level()<5*(before.tier()+1))return result(6);if(!material.is(GearRegistration.STONE.get()))return result(4);next=before.ascend();count=GearRules.stoneCost(before);cost=GearRules.xpCost(before);}
            else return false;
            if(material.getCount()<count)return result(5);if(p.experienceLevel<cost)return result(8);
            GearData.write(changed,next);input.setItem(0,changed);material.shrink(count);p.giveExperienceLevels(-cost);input.setChanged();return result(action==0?1:2);
        }catch(IllegalArgumentException error){return result(9);}
    }
    @Override public boolean stillValid(Player p){return p==owner&&p.isAlive()&&!p.isSpectator();}
    @Override public void removed(Player p){super.removed(p);if(!p.level().isClientSide)clearContainer(p,input);}
    @Override public ItemStack quickMoveStack(Player p,int index){if(index<0||index>=slots.size())return ItemStack.EMPTY;var slot=slots.get(index);if(!slot.hasItem())return ItemStack.EMPTY;var stack=slot.getItem();var copy=stack.copy();boolean moved=index<2?moveItemStackTo(stack,2,38,true):GearRules.eligible(stack)?moveItemStackTo(stack,0,1,false):GearRegistration.material(stack)&&moveItemStackTo(stack,1,2,false);if(!moved)return ItemStack.EMPTY;if(stack.isEmpty())slot.set(ItemStack.EMPTY);else slot.setChanged();slot.onTake(p,stack);return copy;}
}
