package com.macatmovie.livingwind.item;
/** Four dye IDs in the order TL, TR, BL, BR as seen from the front. */
public final class PinwheelColors {
    public static final String KEY="LivingWindBladeColors";
    public static final int DEFAULT=-1;
    // Keep the original 16-bit layout for all-vanilla combinations. Extended combinations
    // use a marker above the 20-bit payload so old saved pinwheels cannot be misinterpreted.
    private static final int EXTENDED=1<<20;
    private static final String[] DEPOT={"maroon","rose","coral","indigo","navy","slate","olive","amber","beige","teal","mint","aqua","verdant","forest","ginger","tan"};
    public static int depotId(String namespace,String path){
        if(!"dye_depot".equals(namespace) || !path.endsWith("_dye"))return -1;
        String name=path.substring(0,path.length()-4);
        for(int i=0;i<DEPOT.length;i++)if(DEPOT[i].equals(name))return 16+i;
        return -1;
    }
    private static final int[] RGB={0xF9FFFE,0xF9801D,0xC74EBD,0x3AB3DA,0xFED83D,0x80C71F,0xF38BAA,0x474F52,0x9D9D97,0x169C9C,0x8932B8,0x3C44AA,0x835432,0x5E7C16,0xB02E26,0x1D1D21,
        0x7B2713,0xFF5E64,0xDF7758,0x331E57,0x153D64,0x4C5E86,0x8C8F2A,0xD7AF00,
        0xE1D5A3,0x2F7B67,0x38CE7D,0x5EF0CC,0x255714,0x32A326,0xCF6121,0xF49C5D};
    private PinwheelColors() {}
    public static int valid(int packed){return (packed>=0 && packed<=65535) || (packed>=EXTENDED && packed<2*EXTENDED) ? packed : DEFAULT;}
    public static int pack(int a,int b,int c,int d){
        if((a|b|c|d)<0 || a>31 || b>31 || c>31 || d>31)return DEFAULT;
        if((a|b|c|d)<16)return a|(b<<4)|(c<<8)|(d<<12);
        return EXTENDED|a|(b<<5)|(c<<10)|(d<<15);
    }
    public static int id(int packed,int blade){
        if(valid(packed)<0 || blade<0 || blade>3)return -1;
        return (packed&EXTENDED)!=0 ? (packed>>>(5*blade))&31 : (packed>>>(4*blade))&15;
    }
    public static int rgb(int packed,int blade){int id=id(packed,blade);return id<0?0xffffff:RGB[id];}
}
