package com.example.glitchtodo;

import android.app.TimePickerDialog;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.example.glitchtodo.model.Routine;
import com.example.glitchtodo.repository.RoutineRepository;
import com.google.android.material.textfield.TextInputEditText;
import java.util.Calendar;

public class AddRoutineActivity extends AppCompatActivity {
    private TextInputEditText title, description; private TextView time; private CheckBox active; private RoutineRepository repo; private Routine current; private int hour, minute;
    @Override protected void onCreate(Bundle b){super.onCreate(b);setContentView(R.layout.activity_add_routine);repo=new RoutineRepository(this);title=findViewById(R.id.routineTitle);description=findViewById(R.id.routineDescription);time=findViewById(R.id.routineTime);active=findViewById(R.id.routineActive);Calendar now=Calendar.getInstance();hour=now.get(Calendar.HOUR_OF_DAY);minute=now.get(Calendar.MINUTE);showTime();time.setOnClickListener(v->new TimePickerDialog(this,(x,h,m)->{hour=h;minute=m;showTime();},hour,minute,false).show());findViewById(R.id.saveRoutine).setOnClickListener(v->save());int id=getIntent().getIntExtra("routine_id",-1);if(id>=0)repo.getById(id,r->runOnUiThread(()->{if(r==null){finish();return;}current=r;title.setText(r.title);description.setText(r.description);active.setChecked(r.isActive);String[] parts=r.time.split(":");hour=Integer.parseInt(parts[0]);minute=Integer.parseInt(parts[1]);showTime();}));}
    private void showTime(){time.setText(String.format(java.util.Locale.getDefault(),"%02d:%02d",hour,minute));}
    private void save(){String t=title.getText()==null?"":title.getText().toString().trim();if(t.isEmpty()){title.setError("Title required");return;}String d=description.getText()==null?"":description.getText().toString().trim();long now=System.currentTimeMillis();if(current==null)current=new Routine(t,d,time.getText().toString(),active.isChecked(),now,now);else{current.title=t;current.description=d;current.time=time.getText().toString();current.isActive=active.isChecked();current.updatedAt=now;}repo.save(current,id->runOnUiThread(this::finish));}
}
