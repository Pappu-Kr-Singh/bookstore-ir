<?xml version="1.0" encoding="UTF-8" ?>
<xsl:stylesheet xmlns:xsl="http://www.w3.org/1999/XSL/Transform" version="1.0" xmlns="http://www.w3.org/1999/xhtml">
    <xsl:output method="xml" indent="yes"/>
    <xsl:output doctype-public="-//W3C//DTD XHTML 1.0 Strict//EN"/>
    <xsl:output doctype-system="http://www.w3.org/TR/xhtml1/DTD/xhtml1-strict.dtd"/>
    <xsl:include href="../bottom.xsl"/>
    <xsl:include href="../javascript.xsl"/>
    <xsl:include href="../repositorytable.xsl"/>
    
    <xsl:template match="/">
        <html xmlns="http://www.w3.org/1999/xhtml" xml:lang="en" lang="en">
            <head>
                <style type="text/css" media="all"> @import "style.css";</style>
                <title>
                    Relationship Selection
                </title>
                <meta http-equiv="Content-Type" content="text/html; charset= ISO-8859-1"/>
                <SCRIPT LANGUAGE="JavaScript">
                    <xsl:call-template name="closewindow"/>
                    <xsl:call-template name="savevalues"/>
                    function changeRelationshipName(form){
                        var type="<xsl:value-of select="/attribute/properties/type"/>";
                        var id=<xsl:value-of select="/attribute/properties/id"/>;
                        var attid=<xsl:value-of select="/attribute/properties/attributeid"/>;
                        var tableid=<xsl:value-of select="/attribute/properties/tableid"/>;
                        var index="0";
                         
                        for (var i = 0; i <xsl:text disable-output-escaping="yes">&lt;</xsl:text> form.elements.length; i++) {                            
                            if ((form.elements[i].name =="radio") <xsl:text disable-output-escaping="yes">&amp;&amp;</xsl:text> (form.elements[i].checked)){
                                index=i;//values+form.elements[i].value+";";
                            }
                        }
                        window.location="attributeedit?id="+id+"<xsl:text disable-output-escaping="yes">&amp;</xsl:text>type="+type+"<xsl:text disable-output-escaping="yes">&amp;</xsl:text>tableid="+tableid+"<xsl:text disable-output-escaping="yes">&amp;</xsl:text>attid="+attid+"<xsl:text disable-output-escaping="yes">&amp;</xsl:text>index="+index;
                    }
                </SCRIPT>
            </head>
            <body>
                <div class="rsselectleft">
                        <p>Relationshipnames</p>
                        <form name="relationshipnameform">
                            <table>
                                <tr>
                                    <td class="tableheading">Select</td>
                                    <td class="tableheading">Name</td>
                                </tr>
                                <xsl:for-each select="attribute/records/worldrecord">
                                    <tr>
                                        <td>
                                            <input>
                                                <xsl:attribute name="type">radio</xsl:attribute> 
                                                <xsl:attribute name="value"><xsl:value-of select="id"/></xsl:attribute>
                                                <xsl:attribute name="name">radio</xsl:attribute>
                                            </input>
                                        </td>
                                        <td><xsl:value-of select="name"/></td>
                                    </tr>
                                </xsl:for-each>
                            </table>
                            <input onClick="changeRelationshipName(this.form);" value="Change List..." name="change" type="button" />
                        </form>
                </div>
                <div class="rsselectcenter">
                    <p>Select a relationship from the list below:</p>
                    <form name="relationshipselection">
                        <table>
                            <tr>
                                <td class="tableheading">Selection</td>
                                <td class="tableheading">Items</td>
                                <td class="tableheading">of</td>
                                <td class="tableheading">Things</td>
                            </tr>
                            <xsl:for-each select="attribute/records/relationship">
                                <tr>
                                    <td>
                                        <input>
                                            <xsl:attribute name="type">checkbox</xsl:attribute> 
                                            <xsl:attribute name="value"><xsl:value-of select="id"/></xsl:attribute>
                                            <xsl:attribute name="name">checkbox</xsl:attribute>
                                        </input>
                                    </td>
                                    <td><xsl:value-of select="relationshipname/worldrecord/name"/></td>
                                    <td>of</td>
                                    <td><xsl:value-of select="relatee/worldrecord/name"/></td>
                                </tr>
                            </xsl:for-each>
                        </table>
                        <input onClick="saveValues(this.form);" value="Okay" name="Ok" type="button" />
                        <input onClick="closeWindow();" value="Close" name="close" type="button" />
                    </form>
                </div>
                <xsl:call-template name="copyright"/>
            </body>
        </html>
    </xsl:template>
</xsl:stylesheet>
