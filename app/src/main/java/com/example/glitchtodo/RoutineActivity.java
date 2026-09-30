package com.example.glitchtodo;

import android.content.Intent;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.*;
import com.example.glitchtodo.model.*;
import com.example.glitchtodo.repository.*;
import com.example.glitchtodo.accountability.AccountabilityClient;
import java.util.*;

public class RoutineActivity extends AppCompatActivity {
    private RoutineRepository routines; private RoutineCompletionRepository completions; private LinearLayout list; private TextView progress;
    @Override protected void onCreate(Bundle b){super.onCreate(b);setContentView(R.layout.activity_routine);routines=new RoutineRepository(this);completions=new RoutineCompletionRepository(this);list=findViewById(R.id.routineList);progress=findViewById(R.id.routineProgress);findViewById(R.id.addRoutineButton).setOnClickListener(v->startActivity(new Intent(this,AddRoutineActivity.class)));completions.reconcileMissed(null);routines.getAll().observe(this,this::render);}
    private void render(List<Routine> data){list.removeAllViews();int total=0;for(Routine r:data){if(!r.isActive)continue;total++;View row=getLayoutInflater().inflate(R.layout.item_routine,list,false);TextView name=row.findViewById(R.id.routineName), meta=row.findViewById(R.id.routineMeta), streak=row.findViewById(R.id.routineStreak);CheckBox check=row.findViewById(R.id.routineDone);name.setText(r.title);meta.setText(r.time+(r.description==null||r.description.isEmpty()?"":" · "+r.description));check.setOnClickListener(v->{boolean completed=check.isChecked(); if(!completed){new androidx.appcompat.app.AlertDialog.Builder(this).setTitle("Mark routine missed?").setMessage("This records a virtual accountability consequence only.").setNegativeButton("Cancel",(d,w)->check.setChecked(true)).setPositiveButton("Continue",(d,w)->{completions.mark(r.id,RoutineCompletion.MISSED,()->runOnUiThread(()->{AccountabilityClient.request(r.title,"routine",0,1,0,msg->android.widget.Toast.makeText(this,msg,android.widget.Toast.LENGTH_LONG).show());render(data);}));}).show();}else completions.mark(r.id,RoutineCompletion.COMPLETED,()->runOnUiThread(()->render(data)));});row.setOnClickListener(v->startActivity(new Intent(this,AddRoutineActivity.class).putExtra("routine_id",r.id)));completions.forToday(r.id,c->runOnUiThread(()->{boolean checked=c!=null&&RoutineCompletion.COMPLETED.equals(c.status);check.setChecked(checked);if(checked)check.setEnabled(false);}));completions.getStreak(r.id,n->runOnUiThread(()->streak.setText("🔥 "+n+" day streak")));list.addView(row);}
        progress.setText("Today's Progress  ·  "+total+" routines");
    }
}
