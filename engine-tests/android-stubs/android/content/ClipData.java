package android.content;
public class ClipData {
    private final Item item;
    private ClipData(CharSequence value){item=new Item(value);}
    public static ClipData newPlainText(CharSequence label,CharSequence value){return new ClipData(value);}
    public int getItemCount(){return 1;}
    public Item getItemAt(int i){if(i!=0)throw new IndexOutOfBoundsException();return item;}
    public static class Item {
        private final CharSequence value;
        Item(CharSequence value){this.value=value;}
        public CharSequence coerceToText(Context context){return value;}
    }
}
