/********************************************************************************/
/*                                                                              */
/*              FrothSubDocument.java                                           */
/*                                                                              */
/*      Synchronize subdocument with base document                              */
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

import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.SimpleAttributeSet;

import org.fife.ui.rsyntaxtextarea.RSyntaxDocument;

class FrothSubDocument extends RSyntaxDocument implements FrothConstants
{


/********************************************************************************/
/*                                                                              */
/*      Private Storage                                                         */
/*                                                                              */
/********************************************************************************/

private FrothDocument   parent_doc;
private FrothSectionContent sub_content;
private boolean is_syncing;


/********************************************************************************/
/*                                                                              */
/*      Constructors                                                            */
/*                                                                              */
/********************************************************************************/

FrothSubDocument(FrothDocument par,FrothSectionContent cnt)
{
   super(par.getTokenMakerFacgtory(),par.getSyntaxStyle(),cnt);
   parent_doc = par;
   sub_content = cnt;
   is_syncing = false;
   setupSyncListeners();
   initializeElements();
}



private void initializeElements()
{
   int length = getLength();
   if (length > 0) {
      writeLock();
      try {
         DefaultDocumentEvent event = new DefaultDocumentEvent(
               0, length, DocumentEvent.EventType.INSERT);
         insertUpdate(event, SimpleAttributeSet.EMPTY);
         event.end();
         fireInsertUpdate(event);
       } 
      finally {
          writeUnlock();
        }  
    }
}



/********************************************************************************/
/*                                                                              */
/*      Synchronize the documents                                               */
/*                                                                              */
/********************************************************************************/

private void setupSyncListeners()
{
   parent_doc.addDocumentListener(new ParentListener());
   addDocumentListener(new ChildListener());
}


private final class ParentListener implements DocumentListener {
   
   @Override public void insertUpdate(DocumentEvent e) {
      if (is_syncing) return;
      int pstart = sub_content.getParentStartOffset();
      int pend = sub_content.getParentEndOffset();
      int coffset = e.getOffset();
      int clen = e.getLength();
      if (coffset >= pstart && coffset <= pend) {
         is_syncing = true;
         try {
            int soffset = coffset - pstart;
            DefaultDocumentEvent sevent = new DefaultDocumentEvent(
                  soffset,clen,DocumentEvent.EventType.INSERT);
            FrothSubDocument.this.insertUpdate(sevent,null);
            fireInsertUpdate(sevent);         
          }
         finally {
            is_syncing = false;
          }
       }
    }
   
   @Override public void removeUpdate(DocumentEvent e) {
      if (is_syncing) return;
      int pstart = sub_content.getParentStartOffset();
      int pemd = sub_content.getParentEndOffset();
      int coffset = e.getOffset();
      int clen = e.getLength();
      
      // Check if the removal overlapped our slice
      if (coffset + clen > pstart && coffset < pemd) {
         is_syncing = true;
         try {
            int soffset = Math.max(0, coffset - pstart);
            int slen = Math.min(sub_content.length() - 1 - soffset, clen);
            if (slen > 0) {
               DefaultDocumentEvent subEvent = new DefaultDocumentEvent(
                     soffset, slen, DocumentEvent.EventType.REMOVE);
               removeUpdate(subEvent);
               fireRemoveUpdate(subEvent);
             }
          }
         finally {
            is_syncing = false;
          }
       }
    }
   
   @Override public void changedUpdate(DocumentEvent e) { }

}       // end of inner class ParentListener 
 

private final class ChildListener implements DocumentListener {
   
   @Override public void insertUpdate(DocumentEvent e) {
      // Content already mutated; notify parent listeners
      // Note: To update parent's internal Element map cleanly without double-inserting
      // into GapContent, standard practice is to mutate via parentDoc or fire events.
    }
   
   @Override public void removeUpdate(DocumentEvent e) {
      // symmetric to insertUpdate
    }
   
   @Override public void changedUpdate(DocumentEvent e) {
      // symmetric to insertUpdate
    }
   
}       // end of inner class ChildListener

}       // end of class FrothSubDocument




/* end of FrothSubDocument.java */

