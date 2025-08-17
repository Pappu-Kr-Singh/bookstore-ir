<?xml version="1.0" encoding="UTF-8" ?>
<xsl:stylesheet xmlns:xsl="http://www.w3.org/1999/XSL/Transform" version="1.0" xmlns="http://www.w3.org/1999/xhtml">
    <xsl:output method="xml" indent="yes"/>
    <xsl:output doctype-public="-//W3C//DTD XHTML 1.0 Strict//EN"/>
    <xsl:output doctype-system="http://www.w3.org/TR/xhtml1/DTD/xhtml1-strict.dtd"/>
    <xsl:include href="../bottom.xsl"/>
    <xsl:include href="../relativetable.xsl"/>
    <xsl:include href="../javascript.xsl"/>
    
    <xsl:template match="/">
        <html xmlns="http://www.w3.org/1999/xhtml" xml:lang="en" lang="en">
            <head>
                <style type="text/css" media="all"> @import "style.css";</style>
                <title>
                    Select a destination
                </title>
                <meta http-equiv="Content-Type" content="text/html; charset= ISO-8859-1"/>
                <SCRIPT LANGUAGE="JavaScript">
                    <xsl:call-template name="getselectedvalues"/>
                    
                    function transferRecords(form){
                        var sourceId="<xsl:value-of select="/*/lastparameters/sourceid"/>";
                        var detailIds="<xsl:value-of select="/*/lastparameters/detailids"/>";
                        var headerId="<xsl:value-of select="/*/lastparameters/headerid"/>";
                        var trxnumber="<xsl:value-of select="/*/lastparameters/trxnumber"/>";
                        var index="<xsl:value-of select="/*/lastparameters/index"/>";
                        var page="<xsl:value-of select="/*/lastparameters/page"/>";
                        var amp="<xsl:text disable-output-escaping="yes">&amp;</xsl:text>";
                        
                        var destinationId=getSelectedValues(form);
                        var location="transferdetails?detailids="+detailIds+amp+"headerid="+headerId+amp+"trxnumber="+trxnumber;
                        
                        if (sourceId !=""){
                            location=location+amp+"sourceid="+sourceId;
                        }
                        if (destinationid!=""){
                            location=location+amp+"destinationid="+destinationId;
                        }
                        if (index!=""){
                            location=location+amp+"index="+index;
                        }
                        if (page!=""){
                            location=location+amp+"page="+page;
                        }
                        window.location=location;
                    }
                </SCRIPT>
            </head>
            <body>
                <p>Select a destination for the transaction</p>
                <form name="selection">
                    <table>
                        <body>
                            <tr>
                                <td>
                                    <tr>
                                        <td class="tableheading">Select</td>
                                        <td class="tableheading">Name</td>
                                        <td class="tableheading">Description</td>
                                    </tr>
                                    <xsl:call-template name="relationshipcolumnheader">
                                        <xsl:with-param name="header" select="/transactioncreate/relationship/displayfields"/>
                                    </xsl:call-template>
                                    
                                    <xsl:call-template name="buildrelativetable">
                                        <xsl:with-param name="records" select="/transactioncreate/relationship"/>
                                        <xsl:with-param name="selectionbox" select="'true'"/>
                                        <xsl:with-param name="selectiontype" select="'radio'"/>
                                    </xsl:call-template>
                                </td>
                            </tr>
                        </body>
                    </table>
                
                    <input type="button" name="Transfer" value="Transfer" onClick="transferRecords(this.form)"/>
                </form>
                <xsl:call-template name="copyright"/>
            </body>
        </html>
    </xsl:template>
</xsl:stylesheet>
