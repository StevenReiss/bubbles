/********************************************************************************/
/*                                                                              */
/*              FrothSectionContent.java                                        */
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

import javax.swing.text.Element;
import javax.swing.text.Position;
import javax.swing.text.Segment;
import javax.swing.undo.UndoableEdit;

import org.fife.ui.rtextarea.RDocumentContent;

import javax.swing.text.BadLocationException;


class FrothSectionContent implements RDocumentContent, FrothConstants
{


/********************************************************************************/
/*                                                                              */
/*      Private Storage                                                         */
/*                                                                              */
/********************************************************************************/

protected FrothDocument base_document;
private int             start_line;
private int             end_line;
protected Position      start_offset;
protected Position      end_offset;



/********************************************************************************/
/*                                                                              */
/*      Constructors                                                            */
/*                                                                              */
/********************************************************************************/

FrothSectionContent(FrothDocument doc,int sline,int eline) 
   throws BadLocationException
{
   base_document = doc;
   start_line = sline;
   end_line = eline;
   computeOffsets();
}


/********************************************************************************/
/*                                                                              */
/*      Access methods                                                          */
/*                                                                              */
/********************************************************************************/

@Override public int length()
{
   return end_offset.getOffset() - start_offset.getOffset();
}


@Override public Position createPosition(int off) 
   throws BadLocationException
{
   return base_document.createPosition(off + start_offset.getOffset());
}


@Override public void getChars(int where,int len,Segment txt)
   throws BadLocationException
{
   base_document.getText(where+start_offset.getOffset(),
         len,txt);
}

@Override public String getString(int where,int len)
   throws BadLocationException
{
   return base_document.getText(where+start_offset.getOffset(),len);
}


@Override public char charAt(int where)
   throws BadLocationException
{
   return base_document.charAt(where+start_offset.getOffset());
}


@Override public UndoableEdit remove(int where,int nitm)
   throws BadLocationException
{
   return base_document.getRContent().remove(
         where+start_offset.getOffset(),nitm);
}


@Override public UndoableEdit insertString(int where,String str)
   throws BadLocationException
{
   return base_document.getRContent().insertString(
         where+start_offset.getOffset(),str);
}



/********************************************************************************/
/*                                                                              */
/*      Get line number positions                                               */
/*                                                                              */
/********************************************************************************/

private void computeOffsets() throws BadLocationException
{
   Element root = base_document.getDefaultRootElement();
   int totallines = root.getElementCount();
   int sline = start_line-1;
   int eline = end_line-1;
   if (sline < 0 || eline >= totallines || sline > eline) {
      throw new IllegalArgumentException("Invalid line range: " + start_line +
            " " + end_line);
    }
   Element selt = root.getElement(sline);
   Element eelt = root.getElement(eline);
   start_offset = base_document.createPosition(selt.getStartOffset());
   end_offset = base_document.createPosition(eelt.getStartOffset());
}




}       // end of class FrothSectionContent




/* end of FrothSectionContent.java */

