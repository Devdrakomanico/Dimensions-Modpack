package br.com.drakomanico.core.inventory;

import java.util.List;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;

/** The actual player inventory, not a copy. Cursor/dragging use normal menu packets. */
public final class DrakoInventoryMenu extends AbstractContainerMenu {
    public final Player owner;
    public final List<CuriosSlots.Entry> curios;
    private final CraftingContainer crafting=new TransientCraftingContainer(this,2,2);
    private final ResultContainer result=new ResultContainer();
    public DrakoInventoryMenu(int id,Inventory inventory){
        super(InventoryRegistration.MENU.get(),id);owner=inventory.player;
        addSlot(new ResultSlot(owner,crafting,result,0,574,244));
        for(int row=0;row<2;row++)for(int col=0;col<2;col++)addSlot(new Slot(crafting,col+row*2,510+col*20,234+row*20));
        // Delegate vanilla armor/offhand callbacks, curse restrictions and slot limits.
        for(int i=5;i<=45;i++){
            int x,y;
            if(i<=8){x=i<=6?24:150;y=switch(i){case 5->118;case 6,7->146;default->174;};}
            else if(i<=35){x=208+((i-9)%9)*20;y=112+((i-9)/9)*20;}
            else if(i<=44){x=208+(i-36)*20;y=200;}
            else{x=150;y=238;}
            addSlot(new NativeSlot(owner.inventoryMenu.slots.get(i),x,y));
        }
        curios=CuriosSlots.create(owner);for(var e:curios)addSlot(new NativeSlot(e.slot(),e.slot().x,e.slot().y));
    }
    @Override public boolean stillValid(Player p){return p==owner && p.isAlive();}
    @Override public void slotsChanged(Container c){
        if(owner.level().isClientSide || !(owner instanceof ServerPlayer p))return;
        ItemStack output=ItemStack.EMPTY;
        var recipe=owner.level().getRecipeManager().getRecipeFor(RecipeType.CRAFTING,crafting,owner.level());
        if(recipe.isPresent() && result.setRecipeUsed(owner.level(),p,recipe.get()))output=recipe.get().assemble(crafting,owner.level().registryAccess());
        result.setItem(0,output);setRemoteSlot(0,output);
        p.connection.send(new ClientboundContainerSetSlotPacket(containerId,incrementStateId(),0,output));
    }
    @Override public ItemStack quickMoveStack(Player p,int index){
        if(index<0||index>=slots.size())return ItemStack.EMPTY;
        Slot slot=slots.get(index);if(!slot.hasItem()||!slot.mayPickup(p))return ItemStack.EMPTY;
        ItemStack stack=slot.getItem(),copy=stack.copy();boolean moved=false;
        if(index==0){moved=moveItemStackTo(stack,9,45,true);if(moved)slot.onQuickCraft(stack,copy);}
        else if(index<9||index>=45)moved=moveItemStackTo(stack,9,45,false);
        else{
            for(int i=46;i<slots.size()&&!moved;i++)if(slots.get(i).mayPlace(stack))moved=moveItemStackTo(stack,i,i+1,false);
            for(int i=5;i<9&&!moved;i++)if(slots.get(i).mayPlace(stack)&&!slots.get(i).hasItem())moved=moveItemStackTo(stack,i,i+1,false);
            if(!moved)moved=index<36?moveItemStackTo(stack,36,45,false):moveItemStackTo(stack,9,36,false);
        }
        if(!moved)return ItemStack.EMPTY;
        if(stack.isEmpty())slot.setByPlayer(ItemStack.EMPTY);else slot.setChanged();
        if(stack.getCount()==copy.getCount())return ItemStack.EMPTY;
        slot.onTake(p,stack);if(index==0&&!stack.isEmpty())p.drop(stack,false);return copy;
    }
    @Override public boolean canTakeItemForPickAll(ItemStack stack,Slot slot){return slot.container!=result && super.canTakeItemForPickAll(stack,slot);}
    @Override public void removed(Player p){super.removed(p);if(!p.level().isClientSide)clearContainer(p,crafting);}
    public static final class NativeSlot extends Slot {
        private final Slot original;
        public boolean visible=true;
        NativeSlot(Slot slot,int x,int y){super(slot.container,slot.getContainerSlot(),x,y);original=slot;}
        @Override public boolean mayPlace(ItemStack s){return original.mayPlace(s);}
        @Override public boolean mayPickup(Player p){return original.mayPickup(p);}
        @Override public boolean isActive(){return visible;}
        @Override public com.mojang.datafixers.util.Pair<net.minecraft.resources.ResourceLocation,net.minecraft.resources.ResourceLocation> getNoItemIcon(){return original.index>=5&&original.index<=8||original.index==45?null:original.getNoItemIcon();}
        @Override public ItemStack getItem(){return original.getItem();}
        @Override public boolean hasItem(){return original.hasItem();}
        @Override public void set(ItemStack s){original.set(s);}
        @Override public ItemStack remove(int n){return original.remove(n);}
        @Override public void setChanged(){original.setChanged();}
        @Override public int getMaxStackSize(){return original.getMaxStackSize();}
        @Override public int getMaxStackSize(ItemStack s){return original.getMaxStackSize(s);}
        @Override public void setByPlayer(ItemStack s){original.setByPlayer(s);}
        @Override public void onTake(Player p,ItemStack s){original.onTake(p,s);}
    }
}


