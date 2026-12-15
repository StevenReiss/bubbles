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

protected RDocumentContent base_content;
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
   base_content = doc.getRContent();
   computeOffsets(doc,sline,eline);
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

int getParentStartOffset() 
{
   return start_offset.getOffset();
}


int getParentEndOffset()
{
   return end_offset.getOffset();
}


@Override public Position createPosition(int off) 
   throws BadLocationException
{
   return base_content.createPosition(getBaseOffset(off));
}


@Override public void getChars(int where,int len,Segment seg)
   throws BadLocationException
{
   int soff = getBaseOffset(where);
   int eoff = getBaseOffset(where+len);
   base_content.getChars(soff,eoff-soff,seg);
}


@Override public String getString(int where,int len)
   throws BadLocationException
{
   int soff = getBaseOffset(where);
   int eoff = getBaseOffset(where+len);
   return base_content.getString(soff,eoff-soff);
}


@Override public char charAt(int where)
   throws BadLocationException
{
   return base_content.charAt(getBaseOffset(where));
}


@Override public UndoableEdit remove(int where,int nitm)
   throws BadLocationException
{
   return base_content.remove(getBaseOffset(where),nitm);
}


@Override public UndoableEdit insertString(int where,String str)
   throws BadLocationException
{
   return base_content.insertString(getBaseOffset(where),str);
}


/********************************************************************************/
/*                                                                              */
/*      Offset methods                                                          */
/*                                                                              */
/********************************************************************************/

protected int getBaseOffset(int off)
{
   return start_offset.getOffset() + off;
}



/********************************************************************************/
/*                                                                              */
/*      Get line number positions                                               */
/*                                                                              */
/********************************************************************************/

protected void computeOffsets(FrothDocument doc,int start,int end) 
      throws BadLocationException
{
   Element root = doc.getDefaultRootElement();
   int totallines = root.getElementCount();
   int sline = start-1;
   int eline = end-1;
   if (sline < 0 || eline >= totallines || sline > eline) {
      throw new IllegalArgumentException("Invalid line range: " + start +
            " " + end);
    }
   Element selt = root.getElement(sline);
   Element eelt = root.getElement(eline);
   start_offset = doc.createPosition(selt.getStartOffset());
   end_offset = doc.createPosition(eelt.getStartOffset());
}




}       // end of class FrothSectionContent




/* end of FrothSectionContent.java */

