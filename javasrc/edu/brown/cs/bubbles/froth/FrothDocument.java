/********************************************************************************/
/*                                                                              */
/*              FrothDocument.java                                              */
/*                                                                              */
/*      Our extension of RSyntaxDocument                                        */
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

import org.fife.ui.rsyntaxtextarea.RSyntaxDocument;
import org.fife.ui.rtextarea.RDocumentContent;

class FrothDocument extends RSyntaxDocument implements FrothConstants
{


/********************************************************************************/
/*                                                                              */
/*      Private Storage                                                         */
/*                                                                              */
/********************************************************************************/

private boolean         is_dirty;


/********************************************************************************/
/*                                                                              */
/*      Constructors                                                            */
/*                                                                              */
/********************************************************************************/

FrothDocument(String style)
{
   super(style);
   
   is_dirty = false;
   
   addDocumentListener(new ChangeListener());
}



/********************************************************************************/
/*                                                                              */
/*      Overrides                                                               */
/*                                                                              */
/********************************************************************************/

RDocumentContent getRContent()
{
   return (RDocumentContent) getContent();
}



/********************************************************************************/
/*                                                                              */
/*      Handle changes                                                          */
/*                                                                              */
/********************************************************************************/

void markClean()
{
   is_dirty = false;
}


boolean isDirty()
{
   return is_dirty;
}


private final class ChangeListener implements DocumentListener {
   
   @Override public void changedUpdate(DocumentEvent e) {
      is_dirty = true;
    }
   
   @Override public void removeUpdate(DocumentEvent e) {
      is_dirty = true;
    }
   
   @Override public void insertUpdate(DocumentEvent e) {
      is_dirty = true;
    }
   
}       // end of inner class ChangeListener



}       // end of class FrothDocument




/* end of FrothDocument.java */

