/********************************************************************************/
/*                                                                              */
/*              BumpClientFoam.java                                             */
/*                                                                              */
/*      Client that uses the FOAM specification manager and then Eclipse        */
/*                                                                              */
/********************************************************************************/
/*      Copyright 2011 Brown University -- Steven P. Reiss                    */
/*********************************************************************************
 *  Copyright 2011, Brown University, Providence, RI.                            *
 *                                                                               *
 *                        All Rights Reserved                                    *
 *                                                                               *
 * This program and the accompanying materials are made available under the      *
 * terms of the Eclipse Public License v1.0 which accompanies this distribution, *
 * and is available at                                                           *
 *      http://www.eclipse.org/legal/epl-v10.html                                *
 *                                                                               *
 ********************************************************************************/



package edu.brown.cs.bubbles.bump;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.StringTokenizer;

import edu.brown.cs.bubbles.board.BoardLog;
import edu.brown.cs.bubbles.board.BoardProperties;
import edu.brown.cs.bubbles.board.BoardSetup;
import edu.brown.cs.ivy.exec.IvyExec;
import edu.brown.cs.ivy.exec.IvyExecQuery;
import edu.brown.cs.ivy.mint.MintControl;
import edu.brown.cs.ivy.mint.MintDefaultReply;

class BumpClientFoam extends BumpClientJava
{


/********************************************************************************/
/*                                                                              */
/*      Private Storage                                                         */
/*                                                                              */
/********************************************************************************/

private boolean         foam_starting;



/********************************************************************************/
/*                                                                              */
/*      Constructors                                                            */
/*                                                                              */
/********************************************************************************/

BumpClientFoam()
{
   foam_starting = false;
   mint_control.register("<BEDROCK SOURCE='ECLIPSE' TYPE='_VAR_0' />",
         new IDEHandler());
}



/********************************************************************************/
/*                                                                              */
/*      Access methods                                                          */
/*                                                                              */
/********************************************************************************/

@Override public String getName()               { return "Foam"; }

@Override public String getServerName()         { return "FOAM"; }



/********************************************************************************/
/*                                                                              */
/*      Foam startup methods                                                    */
/*                                                                              */
/********************************************************************************/


@Override void localStartIDE()
{
   synchronized (this) {
      if (foam_starting) return;
      foam_starting = true;
    }
   
   ensureRunning();
}


private void ensureRunning()
{
   if (checkIfRunning()) return;
   
   BoardProperties bp = BoardProperties.getProperties("Foam");
   
   BoardSetup bs = BoardSetup.getSetup();
   MintControl mc = bs.getMintControl();
   String ws = system_properties.getProperty(BOARD_PROP_WORKSPACE);
   
   File wd = new File(bs.getDefaultWorkspace());
   File lwd = new File(wd,"logs");
   if (!lwd.exists() || !wd.isDirectory()) lwd = wd;
   File logf = new File(lwd,"foam.log");
   logf.delete();
   
   File jarfile = getFoamBinary();
   
   String xcp = bp.getProperty("Foam.class.path",null);
   if (xcp == null) {
      xcp = System.getProperty("java.class.path");
      String ycp = bp.getProperty("Foam.add.path",null);
      if (ycp != null) xcp = ycp + File.pathSeparator + xcp;
    }
   else {
      StringBuffer buf = new StringBuffer();
      StringTokenizer tok = new StringTokenizer(xcp,":;");
      while (tok.hasMoreTokens()) {
         String elt = tok.nextToken();
         if (!elt.startsWith("/") &&  !elt.startsWith("\\")) {
            if (elt.equals("eclipsejar")) {
               elt = BoardSetup.getSetup().getEclipsePath();
             }
            else if (elt.equals("foam.jar") && jarfile != null) {
               elt = jarfile.getPath();
             }
            else {
               elt = getLibraryPath(elt);
             }
          }
         if (buf.length() > 0) buf.append(File.pathSeparator);
         buf.append(elt);
       }
      xcp = buf.toString();
    }
   
   String cls = "edu.brown.cs.foam.fide.FideSystem";
  
   synchronized (this) {
      List<String> args = new ArrayList<>();
      args.add(IvyExecQuery.getJavaPath());
      args.add("-cp");
      args.add(xcp);
      args.add(cls);
      args.add("-m");
      args.add(bs.getMintName());
      if (ws != null) {
         File f1 = new File(ws);
         // assume create
         args.add("-c");
         args.add(f1.getName());
//       args.add("-w");
         args.add(ws);
       }
      args.add("-L");
      args.add(logf.getPath());
      
      // start foam for debugging here
      if (bp.getBoolean("Foam.server.debug")) {
         args.add("-D");
       }
      // add logging options
      
      for (int i = 0; i < 100; ++i) {
         MintDefaultReply rply = new MintDefaultReply();
         String ping = "<FOAM DO='PING' />";
         BoardLog.logD("BUMP","Sent to FOAM: " + ping);
         mc.send(ping,rply,MINT_MSG_FIRST_NON_NULL);
         String rslt;
         if (i == 0) rslt = rply.waitForString(1000);
         else rslt = rply.waitForString();
         BoardLog.logD("BUMP","Ping result: " + rslt);
         if (rslt != null) {
            break;
          }
         if (i == 0) {
            if (System.getProperty("LspBase.DEBUG") != null) {
               runLocally(cls,args);
             }
            else {
               try {
                  IvyExec exec = new IvyExec(args,null,
                        IvyExec.ERROR_OUTPUT);
                  BoardLog.logD("BUMP","Run " + exec.getCommand());
                }
               catch (IOException e) {
                  BoardLog.logE("BUMP","Foam failed to start",e);
                  // exit here
                  break;
                }
             }
          }
         try {
            wait(2000);
          }
         catch (InterruptedException e) { }
       }
    }
}



private File getFoamBinary()
{
   String cp = System.getProperty("java.class.path");
   StringTokenizer tok = new StringTokenizer(cp,File.pathSeparator);
   while (tok.hasMoreTokens()) {
      String pe = tok.nextToken();
      File pf = new File(pe);
      if (pf.getName().equals("foam.jar")) {
         return pf;
       }
    }
   
   String pro = System.getenv("PRO");
   if (pro == null) pro = System.getenv("BROWN_IVY_PRO");
   if (pro == null) pro = "/pro";
   File f0 = new File(pro);
   File f1 = new File(f0,"bubbles");
   File f2 = new File(f1,"dropins");
   File f3 = new File(f2,"foam.jar");
   if (f3.exists()) return f3;
   File f4 = new File(f0,"foam");
   File f5 = new File(f4,"foam.jar");
   
   return f5;
}



private String getLibraryPath(String elt)
{
   String lib = BoardSetup.getSetup().getLibraryPath(elt);
   File flib = new File(lib);
   if (flib.exists()) return lib;
   
   String ourcp = System.getProperty("java.class.path");
   StringTokenizer tok = new StringTokenizer(ourcp,File.pathSeparator);
   while (tok.hasMoreTokens()) {
      String pe = tok.nextToken();
      if (pe.contains(elt) && !pe.contains("bubbles" + elt)) {
         return pe;
       }
      else if (elt.equals("ivy.jar") && pe.contains("ivy/java")) {
         return pe;
       }
    }
   
   String pro = System.getenv("PRO");
   if (pro != null) {
      File f1 = new File(pro);
      File f2 = new File(f1,"ivy");
      File f3 = new File(f2,"lib");
      File f4 = new File(f3,elt);
      if (f4.exists()) return f4.getAbsolutePath();
    }
   
   return elt;
}


/********************************************************************************/
/*                                                                              */
/*      Allow running foam locally                                              */
/*                                                                              */
/********************************************************************************/

private void runLocally(String cmd,List<String> args)
{
   FoamThread ft = new FoamThread(cmd,args);
   ft.start();
}



private static class FoamThread extends Thread {
   
   private String main_class;
   private List<String> arg_list;
   
   FoamThread(String cls,List<String> args) {
      super("FoamMain");
      main_class = cls;
      arg_list = args;
    }
   
   @Override public void run() {
      boolean fnd = false;
      List<String> newargs = new ArrayList<>();
      for (String s : arg_list) {
         if (s.equals(main_class)) fnd = true;
         else if (fnd) {
            newargs.add(s);
          }
         else if (s.startsWith("-D")) {
            String a = s.substring(2);
            int idx = a.indexOf("=");
            String var = a.substring(0,idx);
            String val = a.substring(idx+1).trim();
            System.setProperty(var,val);
          }
       }
      String [] argarr = newargs.toArray(new String[newargs.size()]);
      try {
         Class<?> start = Class.forName(main_class);
         Method m = start.getMethod("main",argarr.getClass());
         m.invoke(null,(Object) argarr);
       }
      catch (Throwable t) {
         BoardLog.logE("BUMP","Problem starting foam locally",t);
       }
    }
   
}       // end of inner class FoamThread


}       // end of class BumpClientFoam




/* end of BumpClientFoam.java */

