package c;
import android.app.*; import android.content.*;
class Terms {
 static final String TEXT="הסכם משתמש - Zix Control\n\n1. השימוש מותר רק במכשיר שלך, או במכשיר שבעליו נתן הסכמה מפורשת.\n2. אסור להשתמש באפליקציה למעקב בסתר, לגניבת מידע או להונאה.\n3. מסך המכשיר הנשלט משודר לשולט. אל תמסור את הקוד לאדם שאינך סומך עליו.\n4. החיבור אינו מוצפן. השתמש רק ברשת פרטית.\n5. השולט יכול לשמור צילום של המסך המשותף בגלריה שלו.\n6. האפליקציה ניתנת כמות שהיא, ללא אחריות.\n\nCreated by Zix";
 static void show(final Activity a,final boolean must){
  final SharedPreferences p=a.getSharedPreferences("zix",0);
  if(must&&p.getBoolean("ok",false))return;
  AlertDialog.Builder b=new AlertDialog.Builder(a).setTitle("Zix Control").setMessage(TEXT).setCancelable(!must);
  b.setPositiveButton(must?"אני מסכים":"סגור",new DialogInterface.OnClickListener(){public void onClick(DialogInterface d,int w){p.edit().putBoolean("ok",true).apply();}});
  if(must)b.setNegativeButton("יציאה",new DialogInterface.OnClickListener(){public void onClick(DialogInterface d,int w){a.finish();}});
  b.show();
 }
}
