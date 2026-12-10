package com.yuvrajbank.app;

import android.app.*;
import android.os.Bundle;
import android.content.*;
import android.database.*;
import android.database.sqlite.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.InputType;
import android.view.*;
import android.widget.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {
    static { System.loadLibrary("yuvrajbank"); }
    private native double calculateEmiC(double principal, double annualRate, int months);

    private static final int NAVY=0xFF082B55, BLUE=0xFF087EAA, CYAN=0xFF00B8C8;
    private static final int PALE=0xFFF1F7FA, INK=0xFF18324B, MUTED=0xFF6D8292;
    private BankDb db;
    private LinearLayout page;
    private long accountNo=10010001L;
    private String customerName="Yuvraj Pawar", customerId="YB1001";
    private String role="Customer";

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        db=new BankDb(this);
        db.seed();
        showLogin();
    }

    private GradientDrawable shape(int color, int radius) {
        GradientDrawable d=new GradientDrawable(); d.setColor(color); d.setCornerRadius(dp(radius)); return d;
    }
    private int dp(int v) { return (int)(v*getResources().getDisplayMetrics().density); }
    private TextView label(String s,int size,int color,boolean bold) {
        TextView t=new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color);
        if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);
        t.setPadding(0,dp(3),0,dp(3)); return t;
    }
    private LinearLayout column(int pad) {
        LinearLayout l=new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(dp(pad),dp(pad),dp(pad),dp(pad)); return l;
    }
    private LinearLayout row() {
        LinearLayout l=new LinearLayout(this); l.setOrientation(LinearLayout.HORIZONTAL);
        l.setGravity(Gravity.CENTER_VERTICAL); return l;
    }
    private void startPage(String title) {
        ScrollView scroll=new ScrollView(this); scroll.setFillViewport(true);
        page=column(18); page.setBackgroundColor(PALE); scroll.addView(page);
        setContentView(scroll);
        LinearLayout header=column(16); header.setBackgroundResource(R.drawable.bg_header);
        TextView brand=label("YUVRAJ BANK",22,Color.WHITE,true);
        header.addView(brand); header.addView(label(title,14,0xFFE5FAFF,false));
        page.addView(header,new LinearLayout.LayoutParams(-1,-2));
        space(page,12);
    }
    private void space(LinearLayout parent,int h) {
        View v=new View(this); parent.addView(v,new LinearLayout.LayoutParams(1,dp(h)));
    }
    private EditText input(String hint,int type) {
        EditText e=new EditText(this); e.setSingleLine(true); e.setHint(hint); e.setInputType(type);
        e.setTextSize(15); e.setPadding(dp(14),dp(8),dp(14),dp(8)); e.setBackgroundResource(R.drawable.bg_input);
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,dp(52)); p.setMargins(0,dp(5),0,dp(5));
        e.setLayoutParams(p); return e;
    }
    private Button action(String text,Runnable r) {
        Button b=new Button(this); b.setText(text); b.setAllCaps(false); b.setTextColor(Color.WHITE);
        b.setTextSize(14); b.setBackgroundResource(R.drawable.bg_button);
        b.setOnClickListener(v->r.run()); return b;
    }
    private void addButton(String text,Runnable r) {
        Button b=action(text,r); LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,dp(48));
        p.setMargins(0,dp(5),0,dp(5)); page.addView(b,p);
    }
    private void addCard(String title,String sub,Runnable click) {
        LinearLayout c=column(14); c.setBackgroundResource(R.drawable.bg_card);
        c.addView(label(title,16,NAVY,true)); c.addView(label(sub,12,MUTED,false));
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2); p.setMargins(0,dp(5),0,dp(5));
        page.addView(c,p); c.setOnClickListener(v->click.run());
    }
    private void message(String s) { Toast.makeText(this,s,Toast.LENGTH_SHORT).show(); }
    private String money(double n) { return String.format(Locale.US,"%,.2f",n); }
    private double number(EditText e) { try{return Double.parseDouble(e.getText().toString().trim());}catch(Exception x){return 0;} }
    private long longNumber(EditText e) { try{return Long.parseLong(e.getText().toString().trim());}catch(Exception x){return 0;} }

    private void showLogin() {
        startPage("Complete Banking Management System");
        page.setGravity(Gravity.CENTER_HORIZONTAL);
        ImageView avatar=new ImageView(this); avatar.setImageResource(R.drawable.yuvraj_profile);
        avatar.setScaleType(ImageView.ScaleType.CENTER_CROP); avatar.setBackgroundResource(R.drawable.bg_avatar);
        avatar.setClipToOutline(true);
        LinearLayout.LayoutParams ap=new LinearLayout.LayoutParams(dp(112),dp(112)); ap.setMargins(0,dp(18),0,dp(8));
        page.addView(avatar,ap);
        page.addView(label("Welcome Back",23,NAVY,true));
        page.addView(label("Secure access to your banking",13,MUTED,false));
        EditText user=input("Username",InputType.TYPE_CLASS_TEXT);
        EditText pass=input("Password",InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD);
        page.addView(user); page.addView(pass);
        Spinner roles=new Spinner(this);
        roles.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,
                new String[]{"Customer","Admin","Employee"}));
        page.addView(roles);
        addButton("LOGIN",()->{
            String u=user.getText().toString().trim(), p=pass.getText().toString();
            String selected=roles.getSelectedItem().toString();
            boolean ok=(selected.equals("Customer")&&u.equals("yuvraj")&&p.equals("1234"))
                    ||(selected.equals("Admin")&&u.equals("admin")&&p.equals("admin123"))
                    ||(selected.equals("Employee")&&u.equals("staff")&&p.equals("staff123"));
            if(ok){role=selected;showDashboard();}
            else message("Invalid demo login. Check README login details.");
        });
        addButton("CREATE NEW CUSTOMER ACCOUNT",this::showRegister);
        space(page,8);
        page.addView(label("Demo: yuvraj / 1234",12,BLUE,true));
        page.addView(label("This is an educational banking simulator.",11,MUTED,false));
    }

    private void showRegister() {
        startPage("Create New Account");
        EditText name=input("Full name",InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        EditText phone=input("Mobile number",InputType.TYPE_CLASS_PHONE);
        EditText email=input("Email address",InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        EditText user=input("Create username",InputType.TYPE_CLASS_TEXT);
        EditText pass=input("Create password (min 4 characters)",InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD);
        page.addView(name);page.addView(phone);page.addView(email);page.addView(user);page.addView(pass);
        addButton("CREATE ACCOUNT",()->{
            String n=name.getText().toString().trim(), ph=phone.getText().toString().trim();
            String em=email.getText().toString().trim(), u=user.getText().toString().trim(), pw=pass.getText().toString();
            if(n.isEmpty()||ph.length()<10||u.isEmpty()||pw.length()<4){message("Enter valid name, mobile, username and password");return;}
            if(db.usernameExists(u)){message("Username already exists");return;}
            long newAcc=db.createCustomer(n,ph,em,u,pw);
            customerName=n; accountNo=newAcc; customerId="YB"+newAcc;
            message("Account created. Account No: "+newAcc); showDashboard();
        });
        addButton("BACK TO LOGIN",this::showLogin);
    }

    private void showDashboard() {
        startPage("Your money. Your future.");
        LinearLayout profile=row();
        ImageView av=new ImageView(this);av.setImageResource(R.drawable.yuvraj_profile);
        av.setScaleType(ImageView.ScaleType.CENTER_CROP);av.setClipToOutline(true);
        profile.addView(av,new LinearLayout.LayoutParams(dp(48),dp(48)));
        LinearLayout who=column(5);who.addView(label("Hello, "+customerName,18,NAVY,true));
        who.addView(label(role+" • Account "+accountNo,11,MUTED,false));profile.addView(who);
        page.addView(profile);space(page,12);
        LinearLayout balance=column(18);balance.setBackgroundResource(R.drawable.bg_balance);
        balance.addView(label("TOTAL AVAILABLE BALANCE",12,0xFFE1FBFF,true));
        balance.addView(label("₹ "+money(db.balance(accountNo)),30,Color.WHITE,true));
        balance.addView(label("Savings Account  •  XXXX "+String.valueOf(accountNo).substring(Math.max(0,String.valueOf(accountNo).length()-4)),11,Color.WHITE,false));
        page.addView(balance);space(page,12);
        page.addView(label("QUICK ACTIONS",14,NAVY,true));
        LinearLayout quick=row();
        quick.addView(action("Deposit",this::showDeposit),new LinearLayout.LayoutParams(0,dp(48),1));
        quick.addView(action("Withdraw",this::showWithdraw),new LinearLayout.LayoutParams(0,dp(48),1));
        quick.addView(action("Transfer",this::showTransfer),new LinearLayout.LayoutParams(0,dp(48),1));
        page.addView(quick);space(page,10);
        page.addView(label("YOUR SERVICES",14,NAVY,true));
        addCard("My Account","Profile, account number and balance",this::showAccount);
        addCard("Cards & ATM","Request a demo debit card or block it",this::showCards);
        addCard("Loans","Explore loan types and submit applications",this::showLoans);
        addCard("EMI Calculator","Calculate monthly loan instalments using C",this::showEmi);
        addCard("FD / RD","Explore fixed and recurring deposits",this::showDeposits);
        addCard("Transactions","View deposits, withdrawals and transfers",this::showHistory);
        addCard("Reports & Support","Bank information and support requests",this::showReports);
        addButton("LOG OUT",this::showLogin);
    }

    private void showAccount() {
        startPage("My Account");
        page.addView(label("ACCOUNT HOLDER",12,BLUE,true));
        page.addView(label(customerName,22,NAVY,true));
        page.addView(label("Customer ID: "+customerId,14,INK,false));
        page.addView(label("Account Number: "+accountNo,14,INK,false));
        page.addView(label("Account Type: Savings (Demo)",14,INK,false));
        page.addView(label("Branch: Yuvraj Bank – Main Branch",14,INK,false));
        page.addView(label("IFSC: YUVR0001001 (fictional demo)",13,MUTED,false));
        page.addView(label("Available Balance: ₹ "+money(db.balance(accountNo)),20,BLUE,true));
        addButton("BACK TO DASHBOARD",this::showDashboard);
    }

    private void showDeposit(){showMoneyForm("Deposit Money","DEPOSIT",false);}
    private void showWithdraw(){showMoneyForm("Withdraw Money","WITHDRAW",false);}
    private void showMoneyForm(String title,String kind,boolean transfer) {
        startPage(title); EditText amount=input("Amount in INR",InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL);
        page.addView(amount);
        addButton("CONFIRM "+kind,()->{
            double a=number(amount);if(a<=0){message("Enter a valid amount");return;}
            if(kind.equals("WITHDRAW")&&a>db.balance(accountNo)){message("Insufficient balance");return;}
            db.changeBalance(accountNo,kind.equals("DEPOSIT")?a:-a);
            db.addTransaction(accountNo,kind,a,kind+" successful");
            message(kind+" successful");showDashboard();
        });
        addButton("CANCEL",this::showDashboard);
    }
    private void showTransfer() {
        startPage("Transfer Money");
        EditText to=input("Receiver account number",InputType.TYPE_CLASS_NUMBER);
        EditText amount=input("Amount in INR",InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL);
        page.addView(to);page.addView(amount);
        addButton("TRANSFER NOW",()->{
            long target=longNumber(to);double a=number(amount);
            if(target<=0||target==accountNo||!db.accountExists(target)){message("Receiver account not found");return;}
            if(a<=0||a>db.balance(accountNo)){message("Invalid amount or insufficient balance");return;}
            db.transfer(accountNo,target,a);
            db.addTransaction(accountNo,"TRANSFER",a,"To account "+target);
            db.addTransaction(target,"RECEIVED",a,"From account "+accountNo);
            message("Transfer successful");showDashboard();
        });
        addButton("CANCEL",this::showDashboard);
    }

    private void showCards() {
        startPage("Cards & ATM");
        addCard("YUVRAJ BANK DEBIT CARD","DEMO CARD • XXXX XXXX XXXX 1001",()->message("This is a virtual demo card."));
        addButton("REQUEST NEW ATM CARD",()->{
            db.addRequest("ATM CARD","Debit card request");
            message("ATM card request submitted (Pending)");showCards();
        });
        addButton("BLOCK DEMO CARD",()->{db.addRequest("CARD BLOCK","Block card request");message("Demo card block request recorded");});
        page.addView(label("No real card or payment network is connected.",12,MUTED,false));
        addButton("BACK",this::showDashboard);
    }

    private void showLoans() {
        startPage("Loan Services");
        String[][] loans={{"Home Loan","8.5% sample rate"},{"Personal Loan","10.5% sample rate"},
                {"Education Loan","7.5% sample rate"},{"Car Loan","9.0% sample rate"},
                {"Business Loan","11.0% sample rate"},{"Gold Loan","9.5% sample rate"},
                {"Agriculture Loan","7.0% sample rate"}};
        for(String[] item:loans) addCard(item[0],item[1]+" • illustrative only",()->loanForm(item[0]));
        addButton("BACK",this::showDashboard);
    }
    private void loanForm(String type) {
        EditText amount=input("Loan amount requested (₹)",InputType.TYPE_CLASS_NUMBER);
        new AlertDialog.Builder(this).setTitle(type+" Application").setMessage("Submit a demo loan application.")
                .setView(amount).setNegativeButton("Cancel",null).setPositiveButton("Submit",(d,w)->{
                    double a=number(amount);if(a<=0){message("Enter valid amount");return;}
                    db.addRequest("LOAN",type+" : ₹"+money(a));message("Loan application submitted");showLoans();
                }).show();
    }

    private void showEmi() {
        startPage("EMI Calculator");
        EditText principal=input("Loan amount (₹)",InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL);
        EditText rate=input("Annual interest rate (%)",InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL);
        EditText years=input("Tenure in years",InputType.TYPE_CLASS_NUMBER);
        page.addView(principal);page.addView(rate);page.addView(years);
        TextView result=label("Your EMI will appear here.",17,NAVY,true);page.addView(result);
        addButton("CALCULATE EMI",()->{
            double p=number(principal),r=number(rate);int y=(int)number(years);
            if(p<=0||r<0||y<=0||y>40){message("Enter valid values");return;}
            double emi=calculateEmiC(p,r,y*12);
            result.setText(String.format(Locale.US,"Monthly EMI: ₹ %.2f\nTotal Interest: ₹ %.2f\nTotal Payment: ₹ %.2f",emi,emi*y*12-p,emi*y*12));
        });
        page.addView(label("EMI calculation is performed by native C code through JNI.",11,MUTED,false));
        addButton("BACK",this::showDashboard);
    }

    private void showDeposits() {
        startPage("FD / RD Schemes");
        addCard("Fixed Deposit (FD)","Deposit a lump sum for a selected period.",()->message("FD information: demo only."));
        addCard("Recurring Deposit (RD)","Save a fixed amount regularly.",()->message("RD information: demo only."));
        addButton("BACK",this::showDashboard);
    }

    private void showHistory() {
        startPage("Transaction History");
        Cursor c=db.getReadableDatabase().rawQuery("SELECT kind,amount,note,created FROM transactions WHERE account=? ORDER BY id DESC",
                new String[]{String.valueOf(accountNo)});
        if(c.getCount()==0)page.addView(label("No transactions yet.",14,MUTED,false));
        while(c.moveToNext()) addCard(c.getString(0)+"  ₹"+money(c.getDouble(1)),c.getString(2)+"\n"+c.getString(3),()->{});
        c.close();addButton("BACK",this::showDashboard);
    }

    private void showReports() {
        startPage("Reports & Support");
        addCard("Bank Information","Yuvraj Bank is a fictional student project.",()->new AlertDialog.Builder(this)
                .setTitle("Yuvraj Bank").setMessage("Demo bank only. No real branch or IFSC exists.")
                .setPositiveButton("OK",null).show());
        addButton("CREATE SUPPORT REQUEST",()->{
            EditText issue=input("Describe your issue",InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_MULTI_LINE);
            new AlertDialog.Builder(this).setTitle("Customer Support").setView(issue)
                    .setNegativeButton("Cancel",null).setPositiveButton("Submit",(d,w)->{
                        db.addRequest("SUPPORT",issue.getText().toString());message("Support request saved");
                    }).show();
        });
        addButton("BACK",this::showDashboard);
    }

    private class BankDb extends SQLiteOpenHelper {
        BankDb(Context c){super(c,"yuvraj_bank.db",null,2);}
        public void onCreate(SQLiteDatabase d){
            d.execSQL("CREATE TABLE customers(account INTEGER PRIMARY KEY AUTOINCREMENT,name TEXT,phone TEXT,email TEXT,username TEXT UNIQUE,password TEXT,balance REAL DEFAULT 0)");
            d.execSQL("CREATE TABLE transactions(id INTEGER PRIMARY KEY AUTOINCREMENT,account INTEGER,kind TEXT,amount REAL,note TEXT,created TEXT)");
            d.execSQL("CREATE TABLE requests(id INTEGER PRIMARY KEY AUTOINCREMENT,account INTEGER,kind TEXT,details TEXT,status TEXT DEFAULT 'PENDING',created TEXT)");
        }
        public void onUpgrade(SQLiteDatabase d,int oldV,int newV){}
        void seed(){
            SQLiteDatabase d=getWritableDatabase();
            Cursor c=d.rawQuery("SELECT account FROM customers WHERE username='yuvraj'",null);
            if(!c.moveToFirst()){
                ContentValues v=new ContentValues();v.put("account",10010001L);v.put("name","Yuvraj Pawar");
                v.put("phone","9999999999");v.put("email","yuvraj@example.com");v.put("username","yuvraj");
                v.put("password","1234");v.put("balance",25750.0);d.insert("customers",null,v);
                v.clear();v.put("account",10010002L);v.put("name","Demo Receiver");v.put("phone","8888888888");
                v.put("email","receiver@example.com");v.put("username","receiver");v.put("password","1234");
                v.put("balance",10000.0);d.insert("customers",null,v);
            }c.close();
        }
        boolean usernameExists(String u){Cursor c=getReadableDatabase().rawQuery("SELECT account FROM customers WHERE username=?",new String[]{u});boolean b=c.moveToFirst();c.close();return b;}
        long createCustomer(String n,String ph,String em,String u,String pw){
            ContentValues v=new ContentValues();v.put("name",n);v.put("phone",ph);v.put("email",em);v.put("username",u);v.put("password",pw);v.put("balance",0);
            return getWritableDatabase().insert("customers",null,v);
        }
        double balance(long a){Cursor c=getReadableDatabase().rawQuery("SELECT balance FROM customers WHERE account=?",new String[]{String.valueOf(a)});double b=0;if(c.moveToFirst())b=c.getDouble(0);c.close();return b;}
        boolean accountExists(long a){Cursor c=getReadableDatabase().rawQuery("SELECT account FROM customers WHERE account=?",new String[]{String.valueOf(a)});boolean b=c.moveToFirst();c.close();return b;}
        void changeBalance(long a,double delta){ContentValues v=new ContentValues();v.put("balance",balance(a)+delta);getWritableDatabase().update("customers",v,"account=?",new String[]{String.valueOf(a)});}
        void transfer(long from,long to,double amount){SQLiteDatabase d=getWritableDatabase();d.beginTransaction();try{changeBalance(from,-amount);changeBalance(to,amount);d.setTransactionSuccessful();}finally{d.endTransaction();}}
        void addTransaction(long a,String k,double amount,String note){ContentValues v=new ContentValues();v.put("account",a);v.put("kind",k);v.put("amount",amount);v.put("note",note);v.put("created",new SimpleDateFormat("dd-MM-yyyy HH:mm",Locale.getDefault()).format(new Date()));getWritableDatabase().insert("transactions",null,v);}
        void addRequest(String k,String details){ContentValues v=new ContentValues();v.put("account",accountNo);v.put("kind",k);v.put("details",details);v.put("status","PENDING");v.put("created",new SimpleDateFormat("dd-MM-yyyy HH:mm",Locale.getDefault()).format(new Date()));getWritableDatabase().insert("requests",null,v);}
    }
}
