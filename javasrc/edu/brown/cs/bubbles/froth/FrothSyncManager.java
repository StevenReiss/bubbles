/********************************************************************************/
/*                                                                              */
/*              ForthSyncManager.java                                           */
/*                                                                              */
/*      description of class                                                    */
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



package edu.brown.cs.bubbles.froth;

import java.awt.event.ActionEvent;
import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.Icon;
import javax.swing.JPopupMenu;

import org.w3c.dom.Element;

import edu.brown.cs.bubbles.bass.BassConstants.BassFlag;
import edu.brown.cs.bubbles.board.BoardImage;
import edu.brown.cs.bubbles.board.BoardLog;
import edu.brown.cs.bubbles.board.BoardSetup;
import edu.brown.cs.bubbles.bump.BumpClient;
import edu.brown.cs.ivy.mint.MintConstants.CommandArgs;
import edu.brown.cs.ivy.xml.IvyXml;

class FrothSyncManager implements FrothConstants
{


/********************************************************************************/
/*                                                                              */
/*      Private Storage                                                         */
/*                                                                              */
/********************************************************************************/

private Map<String,DocumentInfo> doc_map;
private Map<File,DocumentStatus> doc_status;
private boolean update_status;

private static UpdateFlag needs_update_flag = new UpdateFlag("warning_overlay",10);
private static UpdateFlag needs_back_flag = new UpdateFlag("error_overlay",20);


/********************************************************************************/
/*                                                                              */
/*      Constructors                                                            */
/*                                                                              */
/********************************************************************************/

FrothSyncManager()
{
   doc_map = null;
   doc_status = null;
   update_status = true;
   SpecLoader sl = new SpecLoader();
   sl.start();
}



/********************************************************************************/
/*                                                                              */
/*      Access methods                                                          */
/*                                                                              */
/********************************************************************************/

void clearStatus()
{
   update_status = true;
}



/********************************************************************************/
/*                                                                              */
/*      Add buttons for an element based on its status                                             */
/*                                                                              */
/********************************************************************************/

void addButtons(File file,String name,JPopupMenu menu)
{
   if (file == null) return;
   
   BoardLog.logD("FROTH","Add buttons " + name);
   
   checkStatus();
   DocumentStatus ds = doc_status.get(file);
   if (ds == null) return;
   String typ = ds.getType();
   DocumentInfo di = doc_map.get(typ);
   if (di == null) return;
   Map<String,List<String>> totypes = di.getToTypes();
   Set<String> fromtypes = di.getFromTypes();
   Map<String,Boolean> fnd = new HashMap<>();
   for (DocumentStatus doc : doc_status.values()) {
      if (doc.getStatus().equals("EMPTY")) continue; 
      List<String> makes = totypes.get(doc.getType());
      if (makes != null) {
         fnd.put(doc.getType(),true);
         if (!makes.isEmpty()) {
            if (doc.getUpdatedTime() < ds.getUpdatedTime()) {
               BoardLog.logD("FROTH","Update " + doc.getDocument() + " from " +
                     ds.getDocument());
               menu.add(new UpdateAction("Update",
                     ds.getType(),doc.getType(),
                     makes,true));
             }
          }
       }
    }
   for (Map.Entry<String,List<String>> ent : totypes.entrySet()) {
      String ttyp = ent.getKey();
      if (fnd.get(ttyp) != Boolean.TRUE && !ent.getValue().isEmpty()) {
         menu.add(new UpdateAction("Create",
               ds.getType(),ttyp,
               ent.getValue(),false));
         BoardLog.logD("FROTH","Create " + ent.getValue() + " from " +
               ds.getDocument());
       }
    }
   fnd.clear();
   for (DocumentStatus doc : doc_status.values()) {
      if (fromtypes.contains(doc.getType())) {
         fnd.put(doc.getType(),true);
         if (doc.getUpdatedTime() < ds.getUpdatedTime()) {
            List<String> dtyps = List.of(doc.getType());
            menu.add(new UpdateAction("Recreate",ds.getType(),doc.getType(),
                  dtyps,true));
            BoardLog.logD("FROTH","Recreate" + doc.getDocument() + " from " +
                  ds.getDocument());
          }
       }
    }
   for (String ttyp : fromtypes) {
      if (fnd.get(ttyp) != Boolean.TRUE) {
         List<String> dtyps = List.of(ttyp);
         menu.add(new UpdateAction("Create",ds.getType(),
               ttyp,dtyps,false));
         BoardLog.logD("FROTH","Reverse Create" + ttyp + " from " +
               ds.getDocument());
       }
    }
}



private void checkStatus()
{
   if (update_status || doc_status == null) {
      updateStatus();
    }
}


private void updateStatus()
{
   FrothFactory ff = FrothFactory.getFactory();
   Element sts = ff.sendMessageAndWait("STATUS",null,null);
   Map<File,DocumentStatus> rslt = new HashMap<>();
   for (Element dxml : IvyXml.children(sts,"DOCUMENT")) {
      DocumentStatus dsts = new DocumentStatus(dxml);
      File f1 = new File(dsts.getDocument());
      rslt.put(f1,dsts);
    }
   
   for (DocumentStatus dsts : rslt.values()) {
      if (dsts.getStatus().equals("EMPTY")) continue;
      DocumentInfo di = doc_map.get(dsts.getType());
      if (di == null) continue;
    }
   doc_status = rslt;
}



/********************************************************************************/
/*                                                                              */
/*      Handle flags                                                            */
/*                                                                              */
/********************************************************************************/

BassFlag getFlagForName(File file,String name)
{
   if (file == null) return null;
   
   BoardLog.logD("FROTH","Get flags for " + name);
   
   checkStatus();
   DocumentStatus ds = doc_status.get(file);
   if (ds == null) return null;
   
   BassFlag flag = null;
   String upsts = ds.getUpdateStatus();
   switch (upsts) {
      case "NEEDS_UPDATE" :
         flag = needs_update_flag;
         break;
      case "NEEDS_BACK_UPDATE" :
         flag = needs_back_flag;
         break;
      case "UP_TO_DATE" :
         break;
    }
   
   return flag;
}



/********************************************************************************/
/*                                                                              */
/*      Load specification data                                                 */
/*                                                                              */
/********************************************************************************/

private class SpecLoader extends Thread {

   SpecLoader() {
      super("LoadFoamSpecification");
    }
   
   @Override public void run() {
       BumpClient bc = BumpClient.getBump();
       bc.waitForIDE(BoardSetup.getSetup());
       loadSpecificationData();
    }
   
}       // end of inner class SpecLoader



private void loadSpecificationData()
{
   Map<String,DocumentInfo> rslt = new HashMap<>();
   
   FrothFactory ff = FrothFactory.getFactory();
   Element qe = ff.sendMessageAndWait("SPECDATA",null,null);
   Element qe1 = IvyXml.getChild(qe,"FOAM");
   Element qe2 = IvyXml.getChild(qe1,"DOCUMENTS");
   for (Element de : IvyXml.children(qe2,"DOCUMENT")) {
      DocumentInfo di = new DocumentInfo(de);
      String typ = di.getType();
      rslt.put(typ,di);
    }
   
   synchronized (this) {
      doc_map = rslt;
      notifyAll();
    }
}




/********************************************************************************/
/*                                                                              */
/*      Update action                                                           */
/*                                                                              */
/********************************************************************************/

private class UpdateAction extends AbstractAction {
   
   private String source_name;
   private String target_name;
   private String action_name;
   private String target_desc;
   private boolean keep_orig;
   
   UpdateAction(String act,String src,String tgt,List<String> tgts,boolean preserve) {
      super("Update");
      source_name = src;
      target_name = tgt;
      action_name = act;
      keep_orig = preserve;
      StringBuffer buf = new StringBuffer();
      for (String s : tgts) {
         if (!buf.isEmpty()) buf.append(" & ");
         buf.append(s);
       }
      target_desc = buf.toString();
      String name = action_name + " " + target_desc + " from " + source_name;
      putValue(Action.NAME,name);
    }
   
   @Override public void actionPerformed(ActionEvent evt) {
      FrothFactory ff = FrothFactory.getFactory();
      CommandArgs args = new CommandArgs("SOURCE",source_name,
            "TARGET",target_name,
            "PRESERVE",keep_orig);
      Element rslt = ff.sendMessageAndWait("UPDATE",args,null);
      // might want to get RID from result and act when it comes in 
      BoardLog.logD("FROTH","Update reply from FOAM: " + IvyXml.convertXmlToString(rslt));
    }
   
   
   
}


/********************************************************************************/
/*                                                                              */
/*      DocumentInfo -- inforrmation about a type of specification documnent    */
/*                                                                              */
/********************************************************************************/

private class DocumentInfo {
   
   private Element base_xml;
   
   DocumentInfo(Element xml) {
      base_xml = xml;
    }
   
   String getType() { 
      return IvyXml.getAttrString(base_xml,"TYPE"); 
    }
   
   @SuppressWarnings("unused")
   File getFile() {
      BoardSetup bs = BoardSetup.getSetup();
      File ws = new File(bs.getDefaultWorkspace());
      String fnm = IvyXml.getAttrString(base_xml,"NAME");
      fnm = fnm.replace("/",File.separator);
      return new File(ws,fnm);
    }
   
   Map<String,List<String>> getToTypes() {
      Map<String,List<String>> typs = new TreeMap<>();
      for (Element telt : IvyXml.children(base_xml,"TO")) {
         String typ = IvyXml.getAttrString(telt,"TYPE");
         String with = IvyXml.getAttrString(telt,"WITH");
         List<String> elts = typs.get(typ);
         if (elts == null) {
            elts = new ArrayList<>();
            typs.put(typ,elts);
          }
         if (with == null) {
            elts.add(typ);
          }
         else {
            List<String> welts = typs.get(with);
            if (welts == null) {
               welts = new ArrayList<>();
               typs.put(with,welts);
             }
            welts.add(typ);
          }
       }
      return typs;
    }
   
   Set<String> getFromTypes() {
      Set<String> typs = new TreeSet<>();
      for (DocumentInfo di : doc_map.values()) {
         if (di == this) continue;
         String typ = getType();
         for (Element telt : IvyXml.children(di.base_xml,"TO")) {
            if (IvyXml.getAttrBool(telt,"REVERSIBLE")) {
               if (IvyXml.getAttrString(telt,"TYPE").equals(typ)) {
                  typs.add(di.getType());
                }
             }
          }
       }
      return typs;
    }

}


/********************************************************************************/
/*                                                                              */
/*      Document status -- current document status                              */
/*                                                                              */
/********************************************************************************/

private class DocumentStatus {
   
   private Element base_xml;
   
   DocumentStatus(Element xml) {
      base_xml = xml;
    }
   
   String getDocument() {
      return IvyXml.getAttrString(base_xml,"FILE");
    }
   
   @SuppressWarnings("unused")
   String getFromDocument() {
      return IvyXml.getAttrString(base_xml,"FROM");
    }
   
   long getUpdatedTime() {
      return IvyXml.getAttrLong(base_xml,"TIME");
    }
   
   @SuppressWarnings("unused")
   long getModifiedTime() {
      return IvyXml.getAttrLong(base_xml,"MODIFIED",0);
    }
   
   String getStatus() {
      return IvyXml.getAttrString(base_xml,"STATUS");
    }
   
   String getType() {
      return IvyXml.getAttrString(base_xml,"TYPE");
    }
   
   String getUpdateStatus() {
      return IvyXml.getAttrString(base_xml,"UPDATE");
    }
   
}       // end of inner class DocumentStatus


/********************************************************************************/
/*                                                                              */
/*      Flags for marking out-of-date items                                     */
/*                                                                              */
/********************************************************************************/

private static class UpdateFlag implements BassFlag {
   
   private Icon overlay_icon;
   private int flag_priority;
   
   UpdateFlag(String icn,int pri) {
      overlay_icon = BoardImage.getIcon(icn);
      flag_priority = pri;
    }
   
   @Override public Icon getOverlayIcon()               { return overlay_icon; }
   @Override public int getPriority()                   { return flag_priority; }
   
}       // end of inner class UpdateFlag


}       // end of class ForthSyncManager




/* end of ForthSyncManager.java */

