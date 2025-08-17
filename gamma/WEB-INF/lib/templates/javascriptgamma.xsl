<?xml version="1.0" encoding="UTF-8" ?>
<xsl:stylesheet xmlns:xsl="http://www.w3.org/1999/XSL/Transform" version="1.0" xmlns="http://www.w3.org/1999/xhtml">
    <xsl:template name="savevalues">
        function saveValues(form){
            var type="<xsl:value-of select="/attribute/properties/type"/>";
            var id=<xsl:value-of select="/attribute/properties/id"/>;
            var attid=<xsl:value-of select="/attribute/properties/attributeid"/>;
            var tableid=<xsl:value-of select="/attribute/properties/tableid"/>;
            var values="";

            for (var i = 0; i <xsl:text disable-output-escaping="yes">&lt;</xsl:text> form.elements.length; i++) {                            
                if ((form.elements[i].name =="checkbox") <xsl:text disable-output-escaping="yes">&amp;&amp;</xsl:text> (form.elements[i].checked)){
                    values=values+form.elements[i].value+";";
                }
            }
            if (type == "satt"){
                window.location="attributewrite?"+type+"-"+id+"-"+tableid+"-"+attid+"="+values;
            }else{
                window.location="attributewrite?"+type+"-"+id+"-"+attid+"="+values;
            }
        }
    </xsl:template>
    
    <xsl:template name="addtransactiondetail">
        function addTransactionDetail(form){
            var trxNumber="<xsl:value-of select="/products/lastparameters/trxnumber"/>";
            var headerid=<xsl:value-of select="/products/lastparameters/headerid"/>;
            
            var values="";

            for (var i = 0; i <xsl:text disable-output-escaping="yes">&lt;</xsl:text> form.elements.length; i++) {                            
                if ((form.elements[i].name =="checkbox") <xsl:text disable-output-escaping="yes">&amp;&amp;</xsl:text> (form.elements[i].checked)){
                    values=values+form.elements[i].value+";";
                }
            }
            window.location="adddetailproduct?trxnumber="+trxNumber+"<xsl:text disable-output-escaping="yes">&amp;</xsl:text>headerid="+headerid+"<xsl:text disable-output-escaping="yes">&amp;</xsl:text>relativeid="+values;
        }
    </xsl:template>
    
    <xsl:template name="openrepositoryrelection">
        function openRepositorySelection(tableId){
            
        }
    </xsl:template>
    
    <xsl:template name="getselectedvalues">
        function getSelectedValues(form){
            var values="";
            for (var i = 0; i <xsl:text disable-output-escaping="yes">&lt;</xsl:text> form.elements.length; i++) {                            
                if ((form.elements[i].name =="checkbox") <xsl:text disable-output-escaping="yes">&amp;&amp;</xsl:text> (form.elements[i].checked)){
                    values=values+form.elements[i].value+";";
                }
            }
            return values;
        }
    </xsl:template>
    
    <xsl:template name="closewindow">
        function closeWindow(){
            opener.document.location=opener.document.location;
            window.close();
        }
    </xsl:template>
</xsl:stylesheet>
