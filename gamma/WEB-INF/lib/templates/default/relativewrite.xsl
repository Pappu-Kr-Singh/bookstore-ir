<?xml version="1.0" encoding="UTF-8" ?>
<xsl:stylesheet xmlns:xsl="http://www.w3.org/1999/XSL/Transform" version="1.0" xmlns="http://www.w3.org/1999/xhtml">
    <xsl:output method="xml" indent="yes"/>
    <xsl:output doctype-public="-//W3C//DTD XHTML 1.0 Strict//EN"/>
    <xsl:output doctype-system="http://www.w3.org/TR/xhtml1/DTD/xhtml1-strict.dtd"/>
    <xsl:include href="../bottom.xsl"/>
    <xsl:include href="../left.xsl"/>
    <xsl:include href="../top.xsl"/>
    <xsl:include href="../attributetablesedit.xsl"/>
        
    <xsl:template match="/">
        <html xmlns="http://www.w3.org/1999/xhtml" xml:lang="en" lang="en">
            <head>
                <style type="text/css" media="all"> @import "style.css";</style>
                <title>
                    <xsl:value-of select="/relatives/relativerecord/worldrecord/name"/>
                </title>
                <meta http-equiv="Content-Type" content="text/html; charset= ISO-8859-1"/>
                <SCRIPT LANGUAGE="JavaScript">
                    function openDialog(type,recordId,attributeId,tableId){
                        var url="attributeedit?type="+type+"<xsl:text disable-output-escaping="yes">&amp;</xsl:text>id="+recordId+"<xsl:text disable-output-escaping="yes">&amp;</xsl:text>attid="+attributeId+"<xsl:text disable-output-escaping="yes">&amp;</xsl:text>tableid="+tableId;
                        windowHandle = window.open(url);
                        if (!windowHandle.opener)
                            windowHandle.opener = self;
                    }
                    function openRepository(type,recordId,attributeId,tableId,linkid){
                        var url="attributeedit?type="+type+"<xsl:text disable-output-escaping="yes">&amp;</xsl:text>id="+recordId+"<xsl:text disable-output-escaping="yes">&amp;</xsl:text>attid="+attributeId+"<xsl:text disable-output-escaping="yes">&amp;</xsl:text>tableid="+tableId+"<xsl:text disable-output-escaping="yes">&amp;</xsl:text>linkid="+linkid;
                        windowHandle = window.open(url);
                        if (!windowHandle.opener)
                            windowHandle.opener = self;
                    }
                </SCRIPT>
            </head>
            <body>
                <xsl:call-template name="header">
                <xsl:with-param name="output-information" select="/relatives/output-information"/>
                </xsl:call-template>
                
                <xsl:call-template name="leftmargin">
                <xsl:with-param name="output-information" select="/relatives/output-information"/>
                </xsl:call-template>
                
                <div class="center">
                    <xsl:value-of select="/relatives/relativerecord/worldrecord/name"/>
                    <xsl:text> </xsl:text>
                    <xsl:value-of select="/relatives/relativerecord/worldrecord/description"/>
                    <xsl:text> </xsl:text>
                    <xsl:element name="a">
                        <xsl:attribute name="href">relativeview?id=<xsl:value-of select="/relatives/relativerecord/id"/>
                        </xsl:attribute>
                        Stop Editing
                    </xsl:element>
                    
                    <xsl:text> - </xsl:text>
                    <xsl:element name="a">
                        <xsl:attribute name="href">relativewrite?id=<xsl:value-of select="/relatives/relativerecord/id"/>&amp;xml=true
                        </xsl:attribute>
                        XML View
                    </xsl:element>
                    
                    <xsl:element name="form">
                    <xsl:attribute name="method">post</xsl:attribute>
                    <xsl:attribute name="action">relativewrite?id=<xsl:value-of select="/relatives/relativerecord/id"/></xsl:attribute>
                        <br>
                            <br>
                            <input type="text" name="add-{/relatives/relativerecord/worldrecord/tableid}-{/relatives/relativerecord/worldrecord/id}-7" value="{/relatives/relativerecord/worldrecord/address/address1}" />
                            <input type="text" name="add-{/relatives/relativerecord/worldrecord/tableid}-{/relatives/relativerecord/worldrecord/id}-6" value="{/relatives/relativerecord/worldrecord/address/address2}" />
                            <input type="text" name="add-{/relatives/relativerecord/worldrecord/tableid}-{/relatives/relativerecord/worldrecord/id}-5" value="{/relatives/relativerecord/worldrecord/address/building}" />
                            </br>
                            <br>
                            <input type="text" name="add-{/relatives/relativerecord/worldrecord/tableid}-{/relatives/relativerecord/worldrecord/id}-4" value="{/relatives/relativerecord/worldrecord/address/street}" />
                            </br>
                            <br>
                            <input type="text" name="add-{/relatives/relativerecord/worldrecord/tableid}-{/relatives/relativerecord/worldrecord/id}-3" value="{/relatives/relativerecord/worldrecord/address/city}" />
                            <input type="text" name="add-{/relatives/relativerecord/worldrecord/tableid}-{/relatives/relativerecord/worldrecord/id}-2" value="{/relatives/relativerecord/worldrecord/address/state}" />
                            <input type="text" name="add-{/relatives/relativerecord/worldrecord/tableid}-{/relatives/relativerecord/worldrecord/id}-1" value="{/relatives/relativerecord/worldrecord/address/zip}" />
                            </br>
                            <input type="text" name="add-{/relatives/relativerecord/worldrecord/tableid}-{/relatives/relativerecord/worldrecord/id}-0" value="{/relatives/relativerecord/worldrecord/address/country}" />
                        </br>
                    
                        <table>
                            <tr>
                                <td class="tablemaincell">
                                    <table>
                                        <caption>Characteristics</caption>
                                        <tr>
                                            <td class="tableheading">Attribute</td>
                                            <td class="tableheading">Value</td>
                                        </tr>
                                        <xsl:call-template name="staticattributes">
                                            <xsl:with-param name="list" select="/relatives/relativerecord/worldrecord"/>
                                        </xsl:call-template>
                                    </table>
                                </td>
                                <td class="tablemaincell">
                                    <table>
                                        <caption>Attributes</caption>
                                        <tr>
                                            <td class="tableheading">Attribute</td>
                                            <td class="tableheading">Value</td>
                                        </tr>
                                        <xsl:call-template name="relationshipattributes">
                                            <xsl:with-param name="list" select="/relatives/relativerecord"/>
                                        </xsl:call-template>
                                    </table>
                                </td>
                            </tr>
                        </table>
                        <p><input type="submit" name="Save" value="Save"/></p>
                    </xsl:element>
                </div>
                
                <xsl:call-template name="copyright"/>
            </body>
        </html>
    </xsl:template>
</xsl:stylesheet>
